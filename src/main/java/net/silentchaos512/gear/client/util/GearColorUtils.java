package net.silentchaos512.gear.client.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.part.PartList;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.lib.util.ColorBlendAlgorithm;
import net.silentchaos512.lib.util.ColorUtils;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class GearColorUtils {
    private GearColorUtils() {
    }

    public static int getBlendedColorForCompoundMaterial(Collection<? extends MaterialInstance> materials) {
        var colorsIntList = materials.stream()
                .map(mat -> mat.getColor(GearTypes.ALL, PartTypes.MAIN))
                .toList();
        return ColorUtils.blend(ColorBlendAlgorithm.MIXBOX, colorsIntList);
    }

    public static int getBlendedColorForPartInGear(ItemStack stack, PartType partType) {
        var parts = GearData.getConstruction(stack).parts();
        var key = new ColorKey(GearHelper.getType(stack), partType);
        var colors = GEAR_COLOR_CACHE.getIfPresent(parts);
        if (colors != null) {
            Integer cached = colors.get(key);
            if (cached != null) return cached;
        }

        // Calculate and cache the layer color
        var list = parts.getPartsOfType(partType);
        if (!list.isEmpty()) {
            int color = list.getFirst().getColor(key.gearType(), 0, 0);
            if (colors == null) {
                colors = new ConcurrentHashMap<>();
                GEAR_COLOR_CACHE.put(parts, colors);
            }
            colors.put(key, color);
            return color;
        }
        return 0xFFFFFFFF;
    }

    private record ColorKey(GearType gearType, PartType partType) {}

    // Part lists never change, so they are compared by identity (weak keys do that). Hashing their contents every frame
    // takes much longer than calculating the color (#724).
    private static final Cache<PartList.Immutable, Map<ColorKey, Integer>> GEAR_COLOR_CACHE = CacheBuilder.newBuilder()
            .weakKeys()
            .maximumSize(1000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
}
