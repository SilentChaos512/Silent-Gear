package net.silentchaos512.gear.api.item;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.block.Block;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.util.GearHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface GearTool extends GearItem {
    default Tool createToolProperties(ItemStack gear, GearPropertiesData properties, HolderGetter<Block> blocks) {
        return new Tool(List.of(), 1.0f, 2, true);
    }

    @Override
    default void onRecalculatePost(ItemStack gear, @Nullable Player player, GearPropertiesData finalProperties) {
        GearItem.super.onRecalculatePost(gear, player, finalProperties);
        var tool = createToolProperties(gear, finalProperties, BuiltInRegistries.BLOCK);
        if (GearHelper.isBroken(gear)) {
            // Mining speed comes from the tool component, so it must be rewritten for broken gear too (#985)
            gear.set(DataComponents.TOOL, GearHelper.applyBrokenPenalty(tool));
        } else {
            gear.set(DataComponents.TOOL, tool);
            gear.set(DataComponents.WEAPON, new Weapon(2));
        }
    }
}
