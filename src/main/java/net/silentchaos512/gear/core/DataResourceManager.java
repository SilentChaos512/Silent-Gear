package net.silentchaos512.gear.core;

import com.google.gson.*;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.resource.ContextAwareReloadListener;
import net.silentchaos512.gear.gear.GearJsonException;
import net.silentchaos512.gear.network.payload.server.DataResourcesPayload;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataResourceManager<T> extends ContextAwareReloadListener implements ResourceManagerReloadListener, Iterable<T> {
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
    private volatile List<Identifier> errorList = List.of();
    private volatile boolean reloading = false;

    public DataResourceManager(Codec<T> codec, JsonExceptionFactory<?> exceptionFactory, String typeName, String dataPath, String logMarkerName, Logger logger) {
        this.codec = codec;
        this.exceptionFactory = exceptionFactory;
        this.typeName = typeName;
        this.dataPath = dataPath;
        this.logMarker = MarkerManager.getMarker(logMarkerName);
        this.logger = logger;
        this.byNameCodec = Identifier.CODEC.flatXmap(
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
    public T get(Identifier key) {
        return this.snapshot.byKey().get(key);
    }

    public Identifier getKey(T value) {
        return this.snapshot.byValue().get(value);
    }

    public String getPackName(T value) {
        var data = this.snapshot;
        var key = data.byValue().get(value);
        if (key != null) {
            return data.packNameByKey().getOrDefault(key, "UNKNOWN PACK");
        }
        return "UNKNOWN PACK";
    }

    public Set<Identifier> keySet() {
        return this.snapshot.byKey().keySet();
    }

    public Set<Map.Entry<Identifier, T>> entrySet() {
        return this.snapshot.byKey().entrySet();
    }

    public Map<Identifier, T> copyOfMap() {
        return this.snapshot.byKey();
    }

    public Optional<T> getRandom(RandomSource random) {
        return Util.getRandomSafe(this.snapshot.values(), random);
    }

    public boolean containsKey(Identifier name) {
        return this.snapshot.byKey().containsKey(name);
    }

    @Override
    public Iterator<T> iterator() {
        return this.snapshot.values().iterator();
    }

    public Collection<Component> getErrorMessages(ServerPlayer player) {
        var errors = this.errorList;
        if (!errors.isEmpty()) {
            String listStr = errors.stream().map(Identifier::toString).collect(Collectors.joining(", "));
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
        Map<Identifier, Resource> resources = resourceManager.listResources(this.dataPath, s -> s.toString().endsWith(".json"));
        if (resources.isEmpty()) return;

        onReloadPre();
        this.reloading = true;

        try {
            Map<Identifier, T> byKey = new LinkedHashMap<>();
            Map<Identifier, String> packNameByKey = new HashMap<>();
            List<Identifier> errors = new ArrayList<>();
            this.logger.info(this.logMarker, "Reloading {} files", this.typeName);
            var ops = RegistryOps.create(JsonOps.INSTANCE, getDecodingLookup());

            for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
                Identifier id = entry.getKey();
                String path = id.getPath().substring(this.dataPath.length() + 1, id.getPath().length() - ".json".length());
                Identifier name = Identifier.fromNamespaceAndPath(id.getNamespace(), path);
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

                    var value = tryDecode(ops, name, packName, json);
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
    protected void removeInvalid(Identifier key) {
        synchronized (this) {
            var data = this.snapshot;
            if (data.byKey().containsKey(key)) {
                Map<Identifier, T> byKey = new LinkedHashMap<>(data.byKey());
                byKey.remove(key);
                this.snapshot = Snapshot.of(byKey, data.packNameByKey());
            }
            if (!this.errorList.contains(key)) {
                List<Identifier> errors = new ArrayList<>(this.errorList);
                errors.add(key);
                this.errorList = List.copyOf(errors);
            }
        }
    }

    /**
     * The lookup to decode data with. This must be the lookup of the reload in progress, which NeoForge injects
     * before reloading, so that tags in ingredients are bound. Data decoded with a lookup created separately (like
     * {@link VanillaRegistries#createWorldLookup()}) has tags that can never be read, which crashed dedicated servers
     * when salvaging (#957, #980).
     */
    private HolderLookup.Provider getDecodingLookup() {
        HolderLookup.Provider lookup = getRegistryLookup();
        if (lookup == RegistryAccess.EMPTY) {
            // Not reloading through the server (should not happen), so tags will not be available
            this.logger.warn(this.logMarker, "No registry lookup available while reloading {}s, tags in {}s will not work", this.typeName, this.typeName);
            return VanillaRegistries.createWorldLookup();
        }
        return allowMissingTags(lookup);
    }

    /**
     * Wraps a lookup so that tags which do not exist still decode, as an unbound tag that can't be read. Without this,
     * one data file referencing a tag no mod adds would fail the entire reload. Materials with such tags are removed
     * and reported later, by {@code MaterialManager#validateForSync}.
     *
     * @param lookup The lookup to wrap
     * @return A lookup that never fails to find a tag
     */
    public static HolderLookup.Provider allowMissingTags(HolderLookup.Provider lookup) {
        return HolderLookup.Provider.create(lookup.listRegistries()
                .<HolderLookup.RegistryLookup<?>>map(DataResourceManager::allowMissingTags));
    }

    private static <T> HolderLookup.RegistryLookup<T> allowMissingTags(HolderLookup.RegistryLookup<T> lookup) {
        return new HolderLookup.RegistryLookup.Delegate<>() {
            @Override
            public HolderLookup.RegistryLookup<T> parent() {
                return lookup;
            }

            @SuppressWarnings("deprecation")
            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> id) {
                return lookup.get(id).or(() -> Optional.of(HolderSet.emptyNamed(lookup, id)));
            }
        };
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private T tryDecode(DynamicOps<JsonElement> ops, Identifier name, String packName, JsonObject json) {
        this.logger.info(this.logMarker, "Decoding {} \"{}\" in pack \"{}\"", this.typeName, name, packName);

        DataResult<Pair<T, JsonElement>> result;
        try {
            result = this.codec.decode(ops, json);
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
        E create(Identifier resourceName, String packName, Throwable cause);
    }

    public void handleSyncPacket(DataResourcesPayload<T> data, IPayloadContext ctx) {
        var snapshot = Snapshot.of(data.values(), this.snapshot.packNameByKey());
        this.snapshot = snapshot;
        this.logger.info(this.logMarker, "Received {} {}s from server", snapshot.byKey().size(), this.typeName);
    }

    public Stream<T> stream() {
        return this.snapshot.values().stream();
    }

    private record Snapshot<T>(
            Map<Identifier, T> byKey,
            Map<T, Identifier> byValue,
            Map<Identifier, String> packNameByKey,
            List<T> values
    ) {
        static <T> Snapshot<T> empty() {
            return new Snapshot<>(Map.of(), Map.of(), Map.of(), List.of());
        }

        static <T> Snapshot<T> of(Map<Identifier, T> byKey, Map<Identifier, String> packNameByKey) {
            Map<Identifier, T> keys = new LinkedHashMap<>(byKey);
            Map<T, Identifier> values = new LinkedHashMap<>();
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
