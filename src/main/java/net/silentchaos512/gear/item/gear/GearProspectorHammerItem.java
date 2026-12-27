package net.silentchaos512.gear.item.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.setup.SgTags;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TextUtil;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class GearProspectorHammerItem extends GearPickaxeItem {
    public GearProspectorHammerItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(gearType, properties);
    }

    @Override
    public boolean canPerformAction(ItemInstance instance, ItemAbility itemAbility) {
        return getGearType().canPerformAction(itemAbility);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (GearHelper.isBroken(context.getItemInHand()))
            return InteractionResult.PASS;

        int range = getProspectingRange(context.getItemInHand());
        Player player = context.getPlayer();
        Direction face = context.getClickedFace();
        if (range <= 0 || player == null) {
            return GearHelper.useOn(context);
        }
        if (face.getAxis() == Direction.Axis.Y) {
            // Traits like Refractive work on the top and bottom of blocks, so only prospect if none of them did anything
            InteractionResult traitResult = GearHelper.useOn(context);
            if (traitResult != InteractionResult.PASS) {
                return traitResult;
            }
        }

        if (context.getLevel().isClientSide() || !(player instanceof ServerPlayer)) {
            return InteractionResult.SUCCESS;
        }

        Set<BlockState> matches = getTargetedBlocks(context, range, face);

        // List the ores found in chat, if any
        player.sendSystemMessage(listFoundBlocks(matches));

        GearHelper.attemptDamage(context.getItemInHand(), 2, player, context.getHand());
        player.getCooldowns().addCooldown(context.getItemInHand(), 20);

        return InteractionResult.SUCCESS;
    }

    public Integer getProspectingRange(ItemStack stack) {
        return Config.Common.prospectorHammerRange.get();
    }

    private static Component listFoundBlocks(Collection<BlockState> blocksFound) {
        return blocksFound.stream()
                .map(state -> state.getBlock().getName())
                .reduce((t1, t2) -> t1.append(", ").append(t2))
                .orElseGet(() -> TextUtil.translate("item", "prospector_hammer.no_finds"));
    }

    public Set<BlockState> getTargetedBlocks(UseOnContext context, int range, Direction face) {
        Set<BlockState> matches = new HashSet<>();

        Direction direction = face.getOpposite();
        // The two directions across the scanned area
        boolean vertical = direction.getAxis() == Direction.Axis.Y;
        Direction across1 = vertical ? Direction.EAST : direction.getCounterClockWise();
        Direction across2 = vertical ? Direction.SOUTH : Direction.DOWN;
        for (int i = 0; i < range; ++i) {
            for (int j = -1; j <= 1; ++j) {
                for (int k = -1; k <= 1; ++k) {
                    BlockPos pos = context.getClickedPos()
                            .relative(direction, i)
                            .relative(across1, j)
                            .relative(across2, k);

                    BlockState state = context.getLevel().getBlockState(pos);
                    if (state.is(SgTags.Blocks.PROSPECTOR_HAMMER_TARGETS)) {
                        matches.add(state);
                    }
                }
            }
        }

        return matches;
    }
}
