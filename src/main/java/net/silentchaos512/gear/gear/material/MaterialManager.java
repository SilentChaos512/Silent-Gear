package net.silentchaos512.gear.gear.material;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import com.google.gson.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.material.IMaterial;
import net.silentchaos512.gear.gear.GearJsonException;
import net.silentchaos512.gear.gear.MaterialJsonException;
import net.silentchaos512.gear.network.SyncMaterialsPacket;
import net.silentchaos512.gear.util.IngredientLookup;
import net.silentchaos512.gear.util.TextUtil;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@SuppressWarnings("deprecation")
public class MaterialManager implements ResourceManagerReloadListener {
    public static final MaterialManager INSTANCE = new MaterialManager();

    private static final Gson GSON = (new GsonBuilder()).disableHtmlEscaping().create();
    public static final Marker MARKER = MarkerManager.getMarker("MaterialManager");

    private static final String DATA_PATH = "silentgear_materials";
    private static final Map<ResourceLocation, IMaterial> MATERIALS = Collections.synchronizedMap(new LinkedHashMap<>());
    private static final Collection<String> ERROR_LIST = new ArrayList<>();
    private static final Collection<String> INGREDIENT_CONFLICT_LIST = new ArrayList<>();
    // Rebuilt when needed after the materials or their ingredients change. Null means it must be rebuilt.
    private static volatile List<IMaterial> valuesSnapshot = null;
    private static volatile IngredientLookup<IMaterial> lookup = null;
    // Finding these is slow for ingredients that match many items. Replaced after the materials or their ingredients change.
    private static volatile Map<IMaterial, ItemStack> defaultItems = new ConcurrentHashMap<>();

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(DATA_PATH, s -> s.toString().endsWith(".json"));
        if (resources.isEmpty()) return;

        Multimap<String, IMaterial> ingredientConflicts = HashMultimap.create();
        Collection<ResourceLocation> skippedList = new ArrayList<>();

        synchronized (MATERIALS) {
            MATERIALS.clear();
            ERROR_LIST.clear();
            SilentGear.LOGGER.info(MARKER, "Reloading material files");

            String packName = "ERROR";
            for (ResourceLocation id : resources.keySet()) {
                String path = id.getPath().substring(DATA_PATH.length() + 1, id.getPath().length() - ".json".length());
                ResourceLocation name = new ResourceLocation(id.getNamespace(), path);

                Optional<Resource> resourceOptional = resourceManager.getResource(id);
                if (resourceOptional.isPresent()) {
                    Resource iresource = resourceOptional.get();
                    packName = iresource.sourcePackId();
                    // One bad file must not fail the whole reload, which would stop the world from loading (#978)
                    try (InputStream stream = iresource.open()) {
                        JsonObject json = GsonHelper.fromJson(GSON, IOUtils.toString(stream, StandardCharsets.UTF_8), JsonObject.class);
                        if (json == null) {
                            // Something is very wrong or the JSON is somehow empty
                            SilentGear.LOGGER.error(MARKER, "Could not load material {} as it's null or empty", name);
                            ERROR_LIST.add(String.format("%s (%s)", name, packName));
                        } else {
                            // Attempt to deserialize the material
                            IMaterial material = tryDeserialize(name, packName, json);
                            addIngredientChecks(ingredientConflicts, material, json);
                            MATERIALS.put(material.getId(), material);
                        }
                    } catch (Exception ex) {
                        SilentGear.LOGGER.error(MARKER, "Could not load material {} ({}), skipping it", name, packName, ex);
                        ERROR_LIST.add(String.format("%s (%s)", name, packName));
                    }
                }
            }
            onIngredientsChanged();
        }

        checkForIngredientConflicts(ingredientConflicts);
        logSkippedMaterials(skippedList);
    }

    private static IMaterial tryDeserialize(ResourceLocation name, String packName, JsonObject json) {
        SilentGear.LOGGER.info("Deserializing material {} in pack {}", name, packName);
        try {
            return MaterialSerializers.deserialize(name, packName, json);
        } catch (JsonSyntaxException ex) {
            throw new MaterialJsonException(name, packName, ex);
        }
    }

    private static void addIngredientChecks(Multimap<String, IMaterial> map, IMaterial material, JsonObject json) {
        // Adds main ingredient to the map. Used to check for ingredient conflicts.
        JsonObject craftingItemsJson = json.getAsJsonObject("crafting_items");
        if (craftingItemsJson != null && craftingItemsJson.has("main")) {
            JsonElement mainJson = craftingItemsJson.get("main");
            String key = GSON.toJson(mainJson);
            map.put(key, material);
        }
    }

    private static void checkForIngredientConflicts(Multimap<String, IMaterial> map) {
        INGREDIENT_CONFLICT_LIST.clear();

        for (String key : map.keySet()) {
            if (map.get(key).size() > 1) {
                String collect = map.get(key).stream().map(mat -> mat.getId().toString()).collect(Collectors.joining(" and "));
                INGREDIENT_CONFLICT_LIST.add("Conflicting crafting items for: " + collect);
            }
        }
    }

    private static void logSkippedMaterials(Collection<ResourceLocation> list) {
        if (!list.isEmpty()) {
            SilentGear.LOGGER.info("Skipped loading {} material(s), as their conditions were not met. This is usually NOT an error!",
                    list.size());
            SilentGear.LOGGER.info("Skipped materials: {}",
                    list.stream().map(ResourceLocation::toString).collect(Collectors.joining(", ")));
        }
    }

    /**
     * Gets all materials. The list is a snapshot that cannot be modified. It is safe to iterate while materials are
     * reloaded or synced (#926), and it is not copied on every call.
     *
     * @return All materials, in load order
     */
    public static List<IMaterial> getValues() {
        List<IMaterial> ret = valuesSnapshot;
        if (ret == null) {
            synchronized (MATERIALS) {
                ret = List.copyOf(MATERIALS.values());
                valuesSnapshot = ret;
            }
        }
        return ret;
    }

    public static List<IMaterial> getValues(boolean includeChildren) {
        if (includeChildren) {
            return getValues();
        }
        List<IMaterial> list = new ArrayList<>();
        for (IMaterial m : getValues()) {
            if (m.getParent() == null) {
                list.add(m);
            }
        }
        return list;
    }

    /**
     * Clears the cached material list, item lookup, and default items. Call this after materials or their ingredients change,
     * including when tags are reloaded.
     */
    public static void onIngredientsChanged() {
        synchronized (MATERIALS) {
            valuesSnapshot = null;
            lookup = null;
            defaultItems = new ConcurrentHashMap<>();
        }
    }

    public static List<IMaterial> getChildren(IMaterial material) {
        synchronized (MATERIALS) {
            List<IMaterial> list = new ArrayList<>();
            for (IMaterial m : MATERIALS.values()) {
                if (m.getParent() == material) {
                    list.add(m);
                }
            }
            return list;
        }
    }

    @Nullable
    public static IMaterial get(@Nullable ResourceLocation id) {
        if (id == null) return null;

        synchronized (MATERIALS) {
            return MATERIALS.get(id);
        }
    }

    /**
     * Gets the first item that matches the material's ingredient. Used for gear that does not store which item a
     * material came from, such as tools converted from vanilla ones.
     *
     * @param material The material
     * @return A new copy of the item, or an empty stack if nothing matches
     */
    public static ItemStack getDefaultItem(IMaterial material) {
        return defaultItems.computeIfAbsent(material, MaterialManager::findDefaultItem).copy();
    }

    private static ItemStack findDefaultItem(IMaterial material) {
        ItemStack[] items = material.getIngredient().getItems();
        return items.length > 0 ? items[0] : ItemStack.EMPTY;
    }

    @Nullable
    public static IMaterial from(ItemStack stack) {
        if (stack.isEmpty()) return null;

        // Same result as testing every material in order, but much faster with many materials
        List<IMaterial> values = getValues();
        IngredientLookup<IMaterial> current = lookup;
        if (current == null || !current.isFor(values)) {
            current = IngredientLookup.of(values, IMaterial::getIngredient);
            lookup = current;
        }
        return current.find(stack);
    }

    public static void handleSyncPacket(SyncMaterialsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        synchronized (MATERIALS) {
            Map<ResourceLocation, IMaterial> oldMaterials = ImmutableMap.copyOf(MATERIALS);
            MATERIALS.clear();
            for (IMaterial mat : msg.getMaterials()) {
                mat.retainData(oldMaterials.get(mat.getId()));
                MATERIALS.put(mat.getId(), mat);
            }
            onIngredientsChanged();
            SilentGear.LOGGER.info("Read {} materials from server", MATERIALS.size());
        }
        ctx.get().setPacketHandled(true);
    }

    public static Collection<Component> getErrorMessages(ServerPlayer player) {
        Collection<Component> ret = new ArrayList<>();
        if (!ERROR_LIST.isEmpty()) {
            String listStr = String.join(", ", ERROR_LIST);
            ret.add(TextUtil.withColor(Component.literal("[Silent Gear] The following materials failed to load, check your log file:"),
                    ChatFormatting.RED));
            ret.add(Component.literal(listStr));
        }
        INGREDIENT_CONFLICT_LIST.forEach(line -> {
            MutableComponent text = TextUtil.withColor(Component.literal(line), ChatFormatting.YELLOW);
            ret.add(Component.literal("[Silent Gear] ").append(text));
        });
        return ret;
    }
}
