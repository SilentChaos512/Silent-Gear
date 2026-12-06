package net.silentchaos512.gear.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.ICoreItem;
import net.silentchaos512.gear.api.material.IMaterial;
import net.silentchaos512.gear.api.part.IPartData;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.gear.material.MaterialManager;
import net.silentchaos512.gear.gear.part.PartManager;
import net.silentchaos512.gear.gear.trait.TraitManager;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Smoke and regression tests, run with {@code ./gradlew runGameTestServer}. The build fails if a required test fails.
 */
@GameTestHolder(SilentGear.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SgGameTests {
    private static final String EMPTY = "empty";

    private SgGameTests() {}

    /**
     * Silent Gear's materials, parts and traits all load from its data.
     */
    @GameTest(template = EMPTY)
    public static void dataLoads(GameTestHelper helper) {
        if (MaterialManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No materials loaded");
        }
        if (PartManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No parts loaded");
        }
        if (TraitManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No traits loaded");
        }
        helper.succeed();
    }

    /**
     * Gear must stop in its broken state (one durability left) instead of being destroyed, when the config does not
     * allow it to break permanently. Damage of more than one point at a time (sickles cutting many plants, heavy hits
     * on armor, shields blocking) used to go past it and destroy the item (#962, #964, #666).
     */
    @GameTest(template = EMPTY)
    public static void gearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockSurvivalPlayer();
        for (ICoreItem item : List.of(SgItems.SICKLE.get(), SgItems.HELMET.get(), SgItems.SHIELD.get())) {
            // One heavy hit from above the broken state
            checkBreaksWithoutBeingDestroyed(player, item, failures, false, 3, 10);
            checkBreaksWithoutBeingDestroyed(player, item, failures, true, 3, 10);
            // Single points of damage, continuing after it is broken
            checkBreaksWithoutBeingDestroyed(player, item, failures, false, 2, 1, 1, 1);
            checkBreaksWithoutBeingDestroyed(player, item, failures, true, 2, 1, 1, 1);
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Traits that add damage (brittle) must not take gear past its broken state either. Damage was limited before
     * traits added to it, so the extra point destroyed the item (#962, #964, #666).
     */
    @GameTest(template = EMPTY)
    public static void brittleGearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockSurvivalPlayer();
        for (ICoreItem item : List.of(SgItems.SICKLE.get(), SgItems.HELMET.get(), SgItems.SHIELD.get())) {
            ItemStack gear = createGear(item);
            // Brittle at level 10 always activates (10% per level), adding one damage
            setTraits(gear, "silentgear:brittle", 10);
            int maxDamage = gear.getMaxDamage();
            gear.setDamageValue(maxDamage - 2);
            gear.hurtAndBreak(1, player, p -> {});
            String name = String.valueOf(ForgeRegistries.ITEMS.getKey(item.asItem()));
            if (gear.isEmpty()) {
                failures.add(name + " was destroyed by brittle");
            } else if (gear.getDamageValue() != maxDamage - 1) {
                failures.add(String.format("%s should be broken, but has damage %d of %d", name, gear.getDamageValue(), maxDamage));
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #876: two different traits adding a modifier to the same attribute must both apply. They used to share a
     * modifier UUID (made from the attribute and slot only), so one replaced the other.
     */
    @GameTest(template = EMPTY)
    public static void attributeModifiersFromDifferentTraitsStack(GameTestHelper helper) {
        ItemStack chestplate = createGear(SgItems.CHESTPLATE.get());
        // Heavy I: -1% movement speed, light III: +3% movement speed
        setTraits(chestplate, "silentgear:heavy", 1, "silentgear:light", 3);

        AttributeInstance speed = new AttributeInstance(Attributes.MOVEMENT_SPEED, instance -> {});
        speed.setBaseValue(0.1);
        // Applied the way LivingEntity applies equipment modifiers
        chestplate.getAttributeModifiers(EquipmentSlot.CHEST).get(Attributes.MOVEMENT_SPEED).forEach(mod -> {
            speed.removeModifier(mod.getId());
            speed.addTransientModifier(mod);
        });
        double expected = 0.1 * (1 - 0.01 + 0.03);
        if (Math.abs(speed.getValue() - expected) > 1e-6) {
            throw new GameTestAssertException("Movement speed should be " + expected
                    + " (both traits' modifiers applied), but got " + speed.getValue());
        }
        helper.succeed();
    }

    /**
     * Replaces the gear's traits. Takes pairs of trait ID and level.
     */
    private static void setTraits(ItemStack gear, Object... traitsAndLevels) {
        ListTag traits = new ListTag();
        for (int i = 0; i < traitsAndLevels.length; i += 2) {
            CompoundTag trait = new CompoundTag();
            trait.putString("Name", (String) traitsAndLevels[i]);
            trait.putByte("Level", ((Integer) traitsAndLevels[i + 1]).byteValue());
            traits.add(trait);
        }
        gear.getOrCreateTagElement("SGear_Data").getCompound("Properties").put("Traits", traits);
    }

    private static void checkBreaksWithoutBeingDestroyed(Player player, ICoreItem item, List<String> failures, boolean silentGearDamage, int durabilityLeft, int... hits) {
        ItemStack gear = createGear(item);
        // Remove traits, since some (malleable, brittle, ...) change damage amounts at random
        setTraits(gear);
        int maxDamage = gear.getMaxDamage();
        gear.setDamageValue(maxDamage - durabilityLeft);
        for (int amount : hits) {
            if (silentGearDamage) {
                GearHelper.attemptDamage(gear, amount, player, EquipmentSlot.MAINHAND);
            } else {
                gear.hurtAndBreak(amount, player, p -> {});
            }
        }
        String name = ForgeRegistries.ITEMS.getKey(item.asItem()) + (silentGearDamage ? " (attemptDamage)" : " (hurtAndBreak)");
        if (gear.isEmpty()) {
            failures.add(String.format("%s was destroyed by %s damage with %d durability left", name, Arrays.toString(hits), durabilityLeft));
        } else if (gear.getDamageValue() != maxDamage - 1 || !GearHelper.isBroken(gear)) {
            failures.add(String.format("%s should be broken after %s damage, but has damage %d of %d",
                    name, Arrays.toString(hits), gear.getDamageValue(), maxDamage));
        }
    }

    /**
     * Builds gear with an iron main part, feather fletching, and wood for every other required part, so tests
     * don't depend on random materials.
     */
    private static ItemStack createGear(ICoreItem item) {
        return createGear(item, Const.Materials.IRON);
    }

    private static ItemStack createGear(ICoreItem item, DataResource<IMaterial> mainMaterial) {
        List<IPartData> parts = new ArrayList<>();
        for (PartType partType : item.getRequiredParts()) {
            var material = partType == PartType.MAIN ? mainMaterial
                    : partType == PartType.FLETCHING ? Const.Materials.FEATHER
                    : Const.Materials.WOOD;
            parts.add(partType.makeCompoundPart(item.getGearType(), material)
                    .orElseThrow(() -> new GameTestAssertException("No part item for " + partType.getName())));
        }
        return item.construct(parts);
    }
}
