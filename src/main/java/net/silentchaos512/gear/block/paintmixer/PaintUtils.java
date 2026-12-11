package net.silentchaos512.gear.block.paintmixer;

import net.minecraft.util.CommonColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.silentchaos512.gear.api.part.PartList;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgTags;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.lib.util.ColorBlendAlgorithm;
import net.silentchaos512.lib.util.ColorUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.OptionalInt;

public class PaintUtils {
    public static OptionalInt getPaintMixColor(ItemStack stack) {
        if (stack.has(SgDataComponents.PAINT_COLOR)) {
            return OptionalInt.of(Objects.requireNonNull(stack.get(SgDataComponents.PAINT_COLOR)));
        } else if (stack.has(DataComponents.DYE)) {
            var dyeColor = Objects.requireNonNull(stack.get(DataComponents.DYE));
            return OptionalInt.of(CommonColors.TEXTURE_TINT_COLORS.pick(dyeColor));
        } else {
            MaterialInstance material = MaterialInstance.from(stack);
            if (material != null) {
                return OptionalInt.of(material.getColor(GearTypes.ALL.get(), PartTypes.MAIN.get()));
            }
        }
        return OptionalInt.empty();
    }

    public static OptionalInt getPaintOrDyeColor(ItemStack stack) {
        if (stack.has(SgDataComponents.PAINT_COLOR)) {
            return OptionalInt.of(Objects.requireNonNull(stack.get(SgDataComponents.PAINT_COLOR)));
        } else if (stack.has(DataComponents.DYE)) {
            var dyeColor = Objects.requireNonNull(stack.get(DataComponents.DYE));
            return OptionalInt.of(CommonColors.TEXTURE_TINT_COLORS.pick(dyeColor));
        }
        return OptionalInt.empty();
    }

    public static OptionalInt getPaintColor(ItemStack stack) {
        if (stack.has(SgDataComponents.PAINT_COLOR)) {
            return OptionalInt.of(Objects.requireNonNull(stack.get(SgDataComponents.PAINT_COLOR)));
        }
        return OptionalInt.empty();
    }

    public static boolean isPaintMixerInput(ItemStack stack) {
        return isPaintMixerColorInput(stack) || stack.is(SgTags.Items.PAINT_FILLER);
    }

    public static boolean isPaintMixerColorInput(ItemStack stack) {
        return getPaintMixColor(stack).isPresent();
    }

    public static OptionalInt getBlendedColor(PaintMixerBlockEntity container) {
        Collection<Integer> colors = new ArrayList<>();
        for (int i = 0; i < PaintMixerBlockEntity.INPUT_SLOT_COUNT; ++i) {
            var stack = container.getItem(i);
            if (!stack.isEmpty()) {
                var color = getPaintMixColor(stack);
                if (color.isPresent()) {
                    colors.add(color.getAsInt());
                } else if (!stack.is(SgTags.Items.PAINT_FILLER)) {
                    return OptionalInt.empty();
                }
            }
        }
        return OptionalInt.of(ColorUtils.blend(ColorBlendAlgorithm.MIXBOX, colors));
    }

    public static PartInstance paint(PartInstance part, int color) {
        var newItem = part.copyItem();
        newItem.set(SgDataComponents.PAINT_COLOR, color);
        return PartInstance.of(DataResource.part(part.getId()), newItem);
    }

    public static ItemStack paint(ItemStack stack, int color) {
        if (GearHelper.isGear(stack)) {
            var coatingOrMainPart = GearData.getCoatingOrMainPart(stack);
            if (coatingOrMainPart == null) {
                return ItemStack.EMPTY;
            }
            var paintedPart = paint(coatingOrMainPart, color);
            var result = stack.copy();
            GearData.addOrReplacePart(result, paintedPart);
            GearData.recalculateGearData(result, CommonHooks.getCraftingPlayer());
            return result;
        }

        var part = PartInstance.from(stack);
        if (part != null) {
            return paint(part, color).copyItem();
        }
        return ItemStack.EMPTY;
    }

    public static boolean isPainted(PartInstance part) {
        var item = part.getItem();
        return item != null && item.has(SgDataComponents.PAINT_COLOR);
    }

    /**
     * Checks if the item is a gear item with at least one painted part, or a painted part item.
     */
    public static boolean hasPaintToRemove(ItemStack stack) {
        if (GearHelper.isGear(stack)) {
            return GearData.getConstruction(stack).parts().stream().anyMatch(PaintUtils::isPainted);
        }
        return stack.has(SgDataComponents.PAINT_COLOR) && PartInstance.from(stack, false) != null;
    }

    /**
     * Creates a copy of the part with any paint removed. Returns the same part if it was not painted.
     */
    public static PartInstance unpaint(PartInstance part) {
        if (!isPainted(part)) {
            return part;
        }
        var newItem = part.copyItem();
        newItem.remove(SgDataComponents.PAINT_COLOR.get());
        return PartInstance.of(DataResource.part(part.getId()), newItem);
    }

    /**
     * Removes paint from all parts of a gear item, or from a part item. Returns a modified copy of
     * the stack, or an empty stack if there was no paint to remove.
     */
    public static ItemStack unpaint(ItemStack stack, @Nullable Player player) {
        if (!hasPaintToRemove(stack)) {
            return ItemStack.EMPTY;
        }

        if (GearHelper.isGear(stack)) {
            var newPartList = PartList.mutable();
            for (var part : GearData.getConstruction(stack).parts()) {
                newPartList.add(unpaint(part));
            }
            var result = stack.copy();
            GearData.writeConstructionParts(result, newPartList);
            GearData.recalculateGearData(result, player);
            return result;
        }

        var result = stack.copy();
        result.remove(SgDataComponents.PAINT_COLOR.get());
        return result;
    }

    /**
     * Cauldron interaction which washes paint off of gear items and part items, similar to washing
     * dyed leather armor. Consumes one level of water.
     */
    public static InteractionResult washPaintInCauldron(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack itemInHand) {
        if (!hasPaintToRemove(itemInHand)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide()) {
            var result = unpaint(itemInHand, player);
            if (!result.isEmpty()) {
                player.setItemInHand(hand, result);
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
