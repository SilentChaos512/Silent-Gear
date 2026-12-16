package net.silentchaos512.gear.core;

import com.google.gson.*;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.silentchaos512.gear.gear.GearJsonException;
import net.silentchaos512.gear.network.payload.server.DataResourcesPayload;
import net.silentchaos512.gear.util.IngredientLookup;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataResourceManager<T> implements ResourceManagerReloadListener, Iterable<T> {
    private final Codec<T> codec;
    private final JsonExceptionFactory<?> exceptionFactory;
    private final String typeName;
    private final String dataPath;
    private final Marker logMarker;
    private final Logger logger;
    private final Codec<T> byNameCodec;

    /**
     * All loaded values. Never modified after it is published, only replaced as a whole, so other threads (like the
     * client's search tree builder) can read it while data is reloaded or synced (#926).
     */
    private volatile Snapshot<T> snapshot = Snapshot.empty();
    private volatile List<ResourceLocation> errorList = List.of();
    private volatile boolean reloading = false;
    // Built from the snapshot's values when first needed, and rebuilt when the snapshot is replaced or tags change
    private volatile IngredientLookup<T> itemLookup = null;

    public DataResourceManager(Codec<T> codec, JsonExceptionFactory<?> exceptionFactory, String typeName, String dataPath, String logMarkerName, Logger logger) {
        this.codec = codec;
        this.exceptionFactory = exceptionFactory;
        this.typeName = typeName;
        this.dataPath = dataPath;
        this.logMarker = MarkerManager.getMarker(logMarkerName);
        this.logger = logger;
        this.byNameCodec = ResourceLocation.CODEC.flatXmap(
                id -> Optional.ofNullable(get(id))
                        .map(DataResult::success)
                        .orElseGet(() -> DataResult.error(() -> "Unknown " + this.typeName + " key: " + id)),
                component -> Optional.ofNullable(getKey(component))
                        .map(DataResult::success)
                        .orElseGet(() -> DataResult.error(() -> "Unknown " + this.typeName + ": " + component))
        );
    }

    public boolean isReloading() {
        return this.reloading;
    }

    public void validate(T value, JsonObject json) {
        // Do nothing
    }

    public void onReloadPre() {
        // Do nothing
    }

    public void onReloadPost() {
        // Do nothing
    }

    public void attachExtraData(T value, String packName, JsonObject json) {
        // Do nothing
    }

    public Codec<T> byNameCodec() {
        return byNameCodec;
    }

    @Nullable
    public T get(ResourceLocation key) {
        return this.snapshot.byKey().get(key);
    }

    public ResourceLocation getKey(T value) {
        return this.snapshot.byValue().get(value);
    }

    @Nonnull
    public String getPackName(T value) {
        var data = this.snapshot;
        var key = data.byValue().get(value);
        if (key != null) {
            return data.packNameByKey().getOrDefault(key, "UNKNOWN PACK");
        }
        return "UNKNOWN PACK";
    }

    public Set<ResourceLocation> keySet() {
        return this.snapshot.byKey().keySet();
    }

    public Set<Map.Entry<ResourceLocation, T>> entrySet() {
        return this.snapshot.byKey().entrySet();
    }

    public Map<ResourceLocation, T> copyOfMap() {
        return this.snapshot.byKey();
    }

    public Optional<T> getRandom(RandomSource random) {
        return Util.getRandomSafe(this.snapshot.values(), random);
    }

    public boolean containsKey(ResourceLocation name) {
        return this.snapshot.byKey().containsKey(name);
    }

    @NotNull
    @Override
    public Iterator<T> iterator() {
        return this.snapshot.values().iterator();
    }

    public Collection<Component> getErrorMessages(ServerPlayer player) {
        var errors = this.errorList;
        if (!errors.isEmpty()) {
            String listStr = errors.stream().map(ResourceLocation::toString).collect(Collectors.joining(", "));
            // Mutable, since subclasses may append their own messages
            return new ArrayList<>(List.of(
                    Component.literal("[Silent Gear] The following " + this.typeName + "s failed to load, check your log file:")
                            .withStyle(ChatFormatting.RED),
                    Component.literal(listStr)
            ));
        }
        return new ArrayList<>();
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        Gson gson = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(this.dataPath, s -> s.toString().endsWith(".json"));
        if (resources.isEmpty()) return;

        onReloadPre();
        this.reloading = true;

        try {
            Map<ResourceLocation, T> byKey = new LinkedHashMap<>();
            Map<ResourceLocation, String> packNameByKey = new HashMap<>();
            List<ResourceLocation> errors = new ArrayList<>();
            this.logger.info(this.logMarker, "Reloading {} files", this.typeName);

            for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
                ResourceLocation id = entry.getKey();
                String path = id.getPath().substring(this.dataPath.length() + 1, id.getPath().length() - ".json".length());
                ResourceLocation name = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path);
                Resource resource = entry.getValue();
                String packName = resource.sourcePackId();

                // One bad file must not fail the whole reload, which would stop the world from loading (#978)
                try {
                    JsonObject json;
                    try (InputStream stream = resource.open()) {
                        json = GsonHelper.fromJson(gson, IOUtils.toString(stream, StandardCharsets.UTF_8), JsonObject.class);
                    }

                    if (json == null) {
                        this.logger.error(this.logMarker, "Could not load {} \"{}\" as it's null or empty", this.typeName, name);
                        errors.add(name);
                        continue;
                    }

                    var value = tryDecode(name, packName, json);
                    validate(value, json);
                    attachExtraData(value, packName, json);
                    if (byKey.putIfAbsent(name, value) != null) {
                        throw new IllegalArgumentException("Duplicate " + this.typeName + ": " + name);
                    }
                    packNameByKey.put(name, packName);
                } catch (IOException | RuntimeException ex) {
                    this.logger.error(this.logMarker, "Could not load {} \"{}\" from pack \"{}\", skipping it", this.typeName, name, packName, ex);
                    errors.add(name);
                }
            }

            this.snapshot = Snapshot.of(byKey, packNameByKey);
            this.errorList = List.copyOf(errors);

            if (errors.isEmpty()) {
                this.logger.info(this.logMarker, "Decoded {} {}s", byKey.size(), this.typeName);
            } else {
                this.logger.error(this.logMarker, "Decoded {} {}s, {} failed to load: {}", byKey.size(), this.typeName, errors.size(), errors);
            }
        } finally {
            this.reloading = false;
        }

        onReloadPost();
    }

    /**
     * Removes a value that loaded successfully but was found to be invalid later. The key is added to the error list
     * shown to players on login.
     */
    protected void removeInvalid(ResourceLocation key) {
        synchronized (this) {
            var data = this.snapshot;
            if (data.byKey().containsKey(key)) {
                Map<ResourceLocation, T> byKey = new LinkedHashMap<>(data.byKey());
                byKey.remove(key);
                this.snapshot = Snapshot.of(byKey, data.packNameByKey());
            }
            if (!this.errorList.contains(key)) {
                List<ResourceLocation> errors = new ArrayList<>(this.errorList);
                errors.add(key);
                this.errorList = List.copyOf(errors);
            }
        }
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private T tryDecode(ResourceLocation name, String packName, JsonObject json) {
        this.logger.info(this.logMarker, "Decoding {} \"{}\" in pack \"{}\"", this.typeName, name, packName);

        DataResult<Pair<T, JsonElement>> result;
        try {
            result = this.codec.decode(JsonOps.INSTANCE, json);
        } catch (Exception ex) {
            this.logger.info(this.logMarker, "Error decoding {} \"{}\" in pack \"{}\"", this.typeName, name, packName);
            throw this.exceptionFactory.create(name, packName, ex);
        }

        if (result.isSuccess()) {
            return result.result().get().getFirst();
        } else {
            var cause = new JsonSyntaxException(result.error().get().message());
            throw this.exceptionFactory.create(name, packName, cause);
        }
    }

    @FunctionalInterface
    public interface JsonExceptionFactory<E extends GearJsonException> {
        E create(ResourceLocation resourceName, String packName, Throwable cause);
    }

    public void handleSyncPacket(DataResourcesPayload<T> data, IPayloadContext ctx) {
        var snapshot = Snapshot.of(data.values(), this.snapshot.packNameByKey());
        this.snapshot = snapshot;
        this.logger.info(this.logMarker, "Received {} {}s from server", snapshot.byKey().size(), this.typeName);
    }

    public Stream<T> stream() {
        return this.snapshot.values().stream();
    }

    /**
     * Gets a lookup that finds values by their ingredient without testing every value (#682). It is rebuilt when data
     * is reloaded or synced, and after {@link #clearItemLookup()}.
     *
     * @param ingredientGetter Gets the ingredient of a value. Must be the same function on every call.
     * @return The lookup for the current values
     */
    protected IngredientLookup<T> getItemLookup(Function<T, Ingredient> ingredientGetter) {
        List<T> values = this.snapshot.values();
        IngredientLookup<T> current = this.itemLookup;
        if (current == null || !current.isFor(values)) {
            current = IngredientLookup.of(values, ingredientGetter);
            this.itemLookup = current;
        }
        return current;
    }

    /**
     * Clears the item lookup, so it is rebuilt when next needed. Call this when tags change, since tags decide which
     * items many ingredients match.
     */
    public void clearItemLookup() {
        this.itemLookup = null;
    }

    private record Snapshot<T>(
            Map<ResourceLocation, T> byKey,
            Map<T, ResourceLocation> byValue,
            Map<ResourceLocation, String> packNameByKey,
            List<T> values
    ) {
        static <T> Snapshot<T> empty() {
            return new Snapshot<>(Map.of(), Map.of(), Map.of(), List.of());
        }

        static <T> Snapshot<T> of(Map<ResourceLocation, T> byKey, Map<ResourceLocation, String> packNameByKey) {
            Map<ResourceLocation, T> keys = new LinkedHashMap<>(byKey);
            Map<T, ResourceLocation> values = new LinkedHashMap<>();
            keys.forEach((key, value) -> values.put(value, key));
            return new Snapshot<>(
                    Collections.unmodifiableMap(keys),
                    Collections.unmodifiableMap(values),
                    Collections.unmodifiableMap(new HashMap<>(packNameByKey)),
                    List.copyOf(keys.values())
            );
        }
    }
}
