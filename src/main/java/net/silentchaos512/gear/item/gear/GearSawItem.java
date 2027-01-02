package net.silentchaos512.gear.item.gear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.BreakEventHandler;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.util.GearHelper;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class GearSawItem extends GearAxeItem implements BreakEventHandler {
    private static final int MAX_TREE_LOGS = 2048;

    public GearSawItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(gearType, properties);
    }

    @Override
    public void onRecalculatePost(ItemStack gear, @Nullable Player player, GearPropertiesData finalProperties) {
        super.onRecalculatePost(gear, player, finalProperties);
        if (!GearHelper.isBroken(gear)) {
            gear.set(DataComponents.WEAPON, new Weapon(2));
        }
    }

    @Override
    public void onBlockBreakEvent(ItemStack stack, Player player, Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide()) {
            if (isLog(state) && detectTree(level, pos, state.getBlock())) {
                // Don't allow in creative mode.
                if (player.getAbilities().instabuild) {
                    return;
                }

                TreeBreakResult result = new TreeBreakResult(stack, player);
                breakTree(result, level, pos);
                SilentGear.LOGGER.debug("{} chopped down a tree with {} blocks using {}. Max distance: {}",
                        player.getScoreboardName(),
                        result.blocksBroken,
                        stack.getHoverName().getString(),
                        result.maxDepth
                );
            }
        }
    }

    /**
     * Checks whether the log is part of a tree, rather than something built by a player. Follows the logs connected to
     * the starting log (including diagonally, for trees like acacia and cherry) and looks for natural leaves touching
     * them.
     */
    private static boolean detectTree(BlockGetter world, BlockPos start, Block wood) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(start.immutable());
        queue.add(start.immutable());
        Set<BlockPos> foliage = new HashSet<>();

        while (!queue.isEmpty() && visited.size() < MAX_TREE_LOGS) {
            BlockPos pos = queue.poll();
            for (BlockPos neighbor : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (!isWithinTreeRange(start, neighbor)) {
                    continue;
                }
                BlockState neighborState = world.getBlockState(neighbor);
                if (neighborState.getBlock() == wood) {
                    BlockPos immutable = neighbor.immutable();
                    if (visited.add(immutable)) {
                        queue.add(immutable);
                    }
                } else if (isFoliage(neighborState) && foliage.add(neighbor.immutable()) && foliage.size() > 3) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isWithinTreeRange(BlockPos start, BlockPos pos) {
        int xDist = pos.getX() - start.getX();
        int yDist = pos.getY() - start.getY();
        int zDist = pos.getZ() - start.getZ();
        return 9 * xDist * xDist + yDist * yDist + 9 * zDist * zDist < 1000;
    }

    private static boolean isLog(BlockState state) {
        return isLog(state, null);
    }

    private static boolean isLog(BlockState state, @Nullable TreeBreakResult result) {
        if (result != null && result.firstLog != null) {
            return state.getBlock() == result.firstLog;
        }
        return state.is(BlockTags.LOGS) || state.is(Blocks.MUSHROOM_STEM);
    }

    private static boolean isFoliage(BlockState state) {
        // TODO: Add a tag to allow more things to be recognized as foliage?
        if (state.getBlock() == Blocks.SHROOMLIGHT) {
            return true;
        }

        // Ignore player-placed leaves
        if (state.hasProperty(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.PERSISTENT)) {
            return false;
        }

        return state.is(BlockTags.LEAVES) || state.is(BlockTags.WART_BLOCKS)
                || state.is(Blocks.RED_MUSHROOM_BLOCK) || state.is(Blocks.BROWN_MUSHROOM_BLOCK);
    }

    /**
     * Breaks the logs connected to the starting block, then the tree's foliage. Works through the tree one layer at a
     * time instead of recursively, so large trees can't overflow the stack.
     */
    private void breakTree(TreeBreakResult result, Level world, BlockPos startPos) {
        int maxDepth = Config.Common.sawRecursionDepth.get();
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> current = new ArrayDeque<>();
        visited.add(startPos.immutable());
        current.add(startPos.immutable());

        for (int depth = 0; depth <= maxDepth && !current.isEmpty(); ++depth) {
            result.maxDepth = depth;
            Deque<BlockPos> next = new ArrayDeque<>();

            for (BlockPos pos : current) {
                for (BlockPos neighbor : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    if (visited.contains(neighbor) && !neighbor.equals(startPos)) {
                        continue;
                    }
                    BlockPos localPos = neighbor.immutable();
                    BlockState localState = world.getBlockState(localPos);
                    Block localBlock = localState.getBlock();

                    if (!isLog(localState, result)) {
                        continue;
                    }

                    // Remember what logs this tree has, so we don't chop down multiple trees
                    if (result.firstLog == null) {
                        result.firstLog = localBlock;
                    }

                    float localHardness = localState.getDestroySpeed(world, localPos);
                    if (!isCorrectToolForDrops(result.tool, localState) || localHardness < 0 || !isWithinTreeRange(startPos, localPos)) {
                        continue;
                    }

                    visited.add(localPos);
                    if (!result.player.getAbilities().instabuild) {
                        if (world instanceof ServerLevel serverLevel && result.player instanceof ServerPlayer serverPlayer) {
                            localBlock.playerDestroy(serverLevel, serverPlayer, localPos, localState, world.getBlockEntity(localPos), result.tool);
                        }
                        mineBlock(result.tool, world, localState, localPos, result.player);
                        ++result.blocksBroken;
                    }

                    world.removeBlock(localPos, false);
                    next.add(localPos);
                }
            }

            current = next;
        }

        breakFoliage(result, world, startPos, visited);
    }

    /**
     * Breaks the foliage around the broken logs, without using durability. Leaves know how far they are from the
     * nearest log, so following them away from the logs stops where the leaves of another tree begin.
     */
    private static void breakFoliage(TreeBreakResult result, Level world, BlockPos startPos, Set<BlockPos> logs) {
        // The saw may have broken before it got through all the logs
        if (result.tool.isEmpty() || GearHelper.isBroken(result.tool)) {
            return;
        }

        // Find all of it first, since breaking leaves changes the distance of others
        Set<BlockPos> foliage = new LinkedHashSet<>();
        Collection<BlockPos> current = logs;
        for (int distance = 1; distance <= LeavesBlock.DECAY_DISTANCE && !current.isEmpty(); ++distance) {
            List<BlockPos> next = new ArrayList<>();
            for (BlockPos pos : current) {
                for (BlockPos neighbor : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    BlockState state = world.getBlockState(neighbor);
                    if (!isFoliage(state) || !isWithinTreeRange(startPos, neighbor)) {
                        continue;
                    }
                    // Other foliage, like wart blocks and mushroom caps, has no distance
                    if (state.hasProperty(LeavesBlock.DISTANCE)
                            && (state.getValue(LeavesBlock.DISTANCE) != distance || pos.distManhattan(neighbor) != 1)) {
                        continue;
                    }
                    BlockPos immutable = neighbor.immutable();
                    if (foliage.add(immutable)) {
                        next.add(immutable);
                    }
                }
            }
            current = next;
        }

        for (BlockPos pos : foliage) {
            BlockState state = world.getBlockState(pos);
            if (world instanceof ServerLevel serverLevel && result.player instanceof ServerPlayer serverPlayer) {
                state.getBlock().playerDestroy(serverLevel, serverPlayer, pos, state, null, result.tool);
            }
            world.removeBlock(pos, false);
            ++result.blocksBroken;
        }
    }

    private static final class TreeBreakResult {
        final ItemStack tool;
        final Player player;

        int blocksBroken;
        int maxDepth;
        @Nullable Block firstLog;

        private TreeBreakResult(ItemStack tool, Player player) {
            this.tool = tool;
            this.player = player;
        }
    }
}
