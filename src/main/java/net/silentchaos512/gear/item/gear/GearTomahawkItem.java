package net.silentchaos512.gear.item.gear;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.silentchaos512.gear.api.item.GearDiggerTool;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.item.GearWeapon;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.core.component.ThrowableWeapon;
import net.silentchaos512.gear.util.GearHelper;

import java.util.function.Supplier;

/**
 * A throwing axe. Throwing comes from the {@link ThrowableWeapon} component, not from this class. It can chop wood, but
 * does not strip logs, since that would get in the way of throwing it.
 */
public class GearTomahawkItem extends BasicGearItem implements GearDiggerTool, GearWeapon {
    private final Supplier<GearType> gearType;

    public GearTomahawkItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(properties);
        this.gearType = gearType;
    }

    @Override
    public GearType getGearType() {
        return this.gearType.get();
    }

    @Override
    public TagKey<Block> getToolBlockSet(GearPropertiesData properties) {
        return BlockTags.MINEABLE_WITH_AXE;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return GearHelper.getDestroySpeed(stack, state);
    }
}
