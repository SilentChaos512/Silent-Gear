package net.silentchaos512.gear.item.gear;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.util.GearHelper;

/**
 * Lets dispensers use Silent Gear shears like vanilla shears (#938). Broken shears stay in the dispenser and do
 * nothing.
 */
public class GearShearsDispenseBehavior extends ShearsDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource source, ItemStack dispensed) {
        if (GearHelper.isBroken(dispensed)) {
            this.setSuccess(false);
            return dispensed;
        }
        return super.execute(source, dispensed);
    }
}
