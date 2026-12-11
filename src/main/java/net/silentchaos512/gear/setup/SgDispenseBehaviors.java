package net.silentchaos512.gear.setup;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.item.gear.GearShearsDispenseBehavior;

import java.util.List;

public final class SgDispenseBehaviors {
    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, SilentGear.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<GearShearsDispenseBehavior>> GEAR_SHEAR =
            TYPES.register("gear_shear", () -> GearShearsDispenseBehavior.MAP_CODEC);

    /** Dispense behavior list in {@code data/silentgear/dispense_behavior/gear_shears.json} */
    public static final ResourceKey<List<DispenseBehavior>> GEAR_SHEARS =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR, SilentGear.getId("gear_shears"));

    private SgDispenseBehaviors() {
        throw new IllegalAccessError("Utility class");
    }
}
