package net.silentchaos512.gear.gear.material;

import net.silentchaos512.gear.api.material.Material;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A material together with its variants, the materials which differ from it only in crafting item and appearance (for
 * example, wool and all of its colors).
 *
 * @param material The base material
 * @param variants The variants, not including the base material
 * @see Material#isVariantOfParent()
 */
public record MaterialGroup(Material material, List<Material> variants) {
    public MaterialGroup {
        variants = List.copyOf(variants);
    }

    /**
     * Groups variants with their base materials, keeping the order of the given materials. A variant whose base
     * material is not in the collection gets a group of its own.
     */
    public static List<MaterialGroup> group(Collection<Material> materials) {
        var available = new HashSet<>(materials);
        Map<Material, List<Material>> variantsByBase = new LinkedHashMap<>();
        for (Material material : materials) {
            Material base = getBaseMaterial(material);
            if (base == material || !available.contains(base)) {
                variantsByBase.computeIfAbsent(material, m -> new ArrayList<>());
            }
        }
        for (Material material : materials) {
            if (!variantsByBase.containsKey(material)) {
                variantsByBase.get(getBaseMaterial(material)).add(material);
            }
        }
        return variantsByBase.entrySet().stream()
                .map(entry -> new MaterialGroup(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static Material getBaseMaterial(Material material) {
        Material base = material;
        while (base.isVariantOfParent() && base.getParent() != null) {
            base = base.getParent();
        }
        return base;
    }
}
