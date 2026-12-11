package net.silentchaos512.gear.item.gear;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShearDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.util.GearHelper;

/**
 * Lets dispensers use Silent Gear shears like vanilla shears (#938). Broken shears stay in the dispenser and do
 * nothing. Used by the {@code silentgear:gear_shears} dispense behavior list, which gear shears point to through
 * their dispense behavior component.
 */
public final class GearShearsDispenseBehavior implements DispenseBehavior {
    public static final GearShearsDispenseBehavior INSTANCE = new GearShearsDispenseBehavior();
    public static final MapCodec<GearShearsDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private GearShearsDispenseBehavior() {
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        if (GearHelper.isBroken(dispensed)) {
            return DispenseResult.stoppingFailure();
        }
        return ShearDispenseBehavior.INSTANCE.execute(source, dispensed);
    }

    @Override
    public MapCodec<GearShearsDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
