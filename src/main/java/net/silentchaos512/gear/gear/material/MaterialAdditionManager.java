package net.silentchaos512.gear.gear.material;

import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.property.GearPropertyMap;
import net.silentchaos512.gear.api.property.GearPropertyValue;
import net.silentchaos512.gear.api.property.TraitListProperty;
import net.silentchaos512.gear.api.property.TraitListPropertyValue;
import net.silentchaos512.gear.api.traits.TraitInstance;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.lib.resource.DataResourceException;
import net.silentchaos512.lib.resource.DataResourceManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Loads {@link MaterialAddition}s and merges them into materials. This is owned and reloaded by
 * {@link MaterialManager}, so that additions are always loaded before the materials they change. Additions are not
 * synced, since clients receive materials that already include them.
 */
class MaterialAdditionManager extends DataResourceManager<MaterialAddition> {
    MaterialAdditionManager() {
        super(
                MaterialAddition.CODEC,
                DataResourceException::new,
                "material addition",
                "silentgear_material_additions",
                "MaterialAdditionManager",
                SilentGear.LOGGER,
                SilentGear.MOD_NAME
        );
    }

    /**
     * Merges all additions into the given materials. Call this once per reload, on newly loaded materials.
     */
    void applyTo(Map<Identifier, Material> materials) {
        // Sorted by ID, so the result does not depend on the order files are found in
        Map<Identifier, List<Change>> changesByTarget = new TreeMap<>();

        for (var entry : List.copyOf(entrySet())) {
            Identifier id = entry.getKey();
            MaterialAddition addition = entry.getValue();
            Material material = materials.get(addition.target());

            if (material == null) {
                // Not an error, the material could belong to an optional mod
                SilentGear.LOGGER.debug("Skipping material addition \"{}\", there is no material \"{}\"", id, addition.target());
                continue;
            }

            String problem = findProblem(material);
            if (problem != null) {
                SilentGear.LOGGER.error("Material addition \"{}\" (from pack \"{}\") cannot be applied to \"{}\": {}",
                        id, getPackName(addition), addition.target(), problem);
                removeInvalid(id);
                continue;
            }

            var changes = changesByTarget.computeIfAbsent(addition.target(), target -> new ArrayList<>());
            addition.properties().forEach((partType, properties) -> changes.add(new Change(id, addition, partType, properties)));
        }

        changesByTarget.forEach((target, changes) -> {
            changes.sort(Comparator.<Change>comparingInt(change -> change.addition().priority()).thenComparing(Change::id));
            applyChanges(target, (AbstractMaterial) materials.get(target), changes);
        });
    }

    private static String findProblem(Material material) {
        if (!(material instanceof AbstractMaterial) || material instanceof CompoundMaterial) {
            return "this type of material does not have its own properties";
        }
        if (material.getParent() != null) {
            // Any property added to a child would hide the other properties it inherits for that part
            return "it inherits its properties, add to its parent instead";
        }
        return null;
    }

    private static void applyChanges(Identifier target, AbstractMaterial material, List<Change> changes) {
        List<PropertyChange> propertyChanges = new ArrayList<>();
        for (Change change : changes) {
            // The part type must be added even if there are no properties, since that makes the material support the part
            material.properties.putIfAbsent(change.partType(), new GearPropertyMap());
            change.properties().asMap().forEach((key, values) ->
                    propertyChanges.add(new PropertyChange(change, key, List.copyOf(values))));
        }

        // General keys first ("traits" before "traits/sword"), since a new key for a gear type copies the general traits
        propertyChanges.sort(Comparator.comparingInt(change -> getDepth(change.key())));

        for (PropertyChange change : propertyChanges) {
            // Copy, since the loaded map could be immutable
            var properties = new GearPropertyMap(material.properties.get(change.source().partType()));
            applyProperty(target, properties, change);
            material.properties.put(change.source().partType(), properties);
        }
    }

    private static void applyProperty(Identifier target, GearPropertyMap properties, PropertyChange change) {
        PropertyKey<?, ?> key = change.key();
        boolean replace = change.source().addition().replace();

        if (!replace && key.property() instanceof TraitListProperty) {
            // If there is no list for this exact key, this gets the list it would inherit from a more general key.
            // Those traits must be included, or the new list would hide them.
            var combined = combineTraits(properties.get(key), change.values());
            properties.replaceValues(key, List.of(TraitListPropertyValue.from(combined)));
        } else if (replace || !properties.containsKey(key)) {
            properties.replaceValues(key, change.values());
        } else if (!List.copyOf(properties.get(key)).equals(change.values())) {
            SilentGear.LOGGER.warn("Material addition \"{}\" did not change \"{}\" of \"{}\", which is already set. Use \"replace\": true to change it.",
                    change.source().id(), key.key(), target);
        }
    }

    /**
     * Combines trait lists. If both have a trait, the one with the higher level is kept.
     */
    private static List<TraitInstance> combineTraits(Collection<GearPropertyValue<?>> current, Collection<GearPropertyValue<?>> added) {
        List<TraitInstance> result = new ArrayList<>(getTraits(current));
        for (TraitInstance trait : getTraits(added)) {
            int index = 0;
            while (index < result.size() && !result.get(index).getTraitId().equals(trait.getTraitId())) {
                ++index;
            }
            if (index == result.size()) {
                result.add(trait);
            } else if (trait.getLevel() > result.get(index).getLevel()) {
                result.set(index, trait);
            }
        }
        return result;
    }

    private static List<TraitInstance> getTraits(Collection<GearPropertyValue<?>> values) {
        List<TraitInstance> result = new ArrayList<>();
        for (GearPropertyValue<?> value : values) {
            if (value instanceof TraitListPropertyValue traitList) {
                result.addAll(traitList.value());
            }
        }
        return result;
    }

    private static int getDepth(PropertyKey<?, ?> key) {
        int depth = 0;
        for (PropertyKey<?, ?> parent = key.getParent(); parent != null; parent = parent.getParent()) {
            ++depth;
        }
        return depth;
    }

    private record Change(Identifier id, MaterialAddition addition, PartType partType, GearPropertyMap properties) {
    }

    private record PropertyChange(Change source, PropertyKey<?, ?> key, List<GearPropertyValue<?>> values) {
    }
}
