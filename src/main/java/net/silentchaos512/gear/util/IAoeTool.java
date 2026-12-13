package net.silentchaos512.gear.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.silentchaos512.gear.Config;
import net.silentchaos512.lib.util.MathUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public interface IAoeTool {
    default int getAoeRadius(ItemStack stack) {
        return 1 + TraitHelper.getTraitLevel(stack, Const.Traits.WIDEN);
    }

    /**
     * Call {@link net.minecraft.world.item.Item}'s {@code rayTrace} method inside this.
     *
     * @param world  The world
     * @param player The player
     * @return The ray trace result
     */
    @Nullable
    HitResult rayTraceBlocks(Level world, Player player);

    default List<BlockPos> getExtraBlocks(Level world, @Nullable BlockHitResult rt, Player player, ItemStack stack) {
        if (rt == null || rt.getBlockPos() == null || rt.getDirection() == null)
            return new ArrayList<>();
        return getExtraBlocks(world, rt.getBlockPos(), rt.getDirection(), player, stack);
    }

    /**
     * Gets the other blocks to break around the block at {@code pos}, which is being mined from the given face.
     */
    default List<BlockPos> getExtraBlocks(Level world, BlockPos pos, Direction face, Player player, ItemStack stack) {
        List<BlockPos> positions = new ArrayList<>();

        if (player.isCrouching())
            return positions;

        BlockState state = world.getBlockState(pos);

        if (isEffectiveOnBlock(stack, state, player)) {
            Direction dir1, dir2;
            dir2 = switch (face.getAxis()) {
                case Y -> {
                    dir1 = Direction.SOUTH;
                    yield Direction.EAST;
                }
                case X -> {
                    dir1 = Direction.UP;
                    yield Direction.SOUTH;
                }
                default -> {
                    dir1 = Direction.UP;
                    yield Direction.EAST; // Z
                }
            };

            int r = getAoeRadius(stack);
            for (int i = -r; i <= r; ++i) {
                for (int j = -r; j <= r; ++j) {
                    if (!(i == 0 && j == 0)) {
                        attemptAddExtraBlock(world, state, pos.relative(dir1, i).relative(dir2, j), stack, player, positions);
                    }
                }
            }
        }

        return positions;
    }

    default boolean isEffectiveOnBlock(ItemStack stack, BlockState state, Player player) {
        boolean isCorrectTool = stack.getItem().isCorrectToolForDrops(stack, state);
        return isCorrectTool && stack.getDestroySpeed(state) > 1f;
    }

    default void attemptAddExtraBlock(Level world, BlockState state, BlockPos pos, ItemStack stack, Player player, List<BlockPos> list) {
        final BlockState state1 = world.getBlockState(pos);
        // Prevent breaking of unbreakable blocks, like bedrock
        if (state1.getDestroySpeed(world, pos) < 0) return;

        if (!world.isEmptyBlock(pos)
                && BreakHandler.areBlocksSimilar(state, state1)
                && isEffectiveOnBlock(stack, state1, player)) {
            list.add(pos);
        }
    }

    enum MatchMode {
        LOOSE, MODERATE, STRICT
    }

    /**
     * Handles actual AOE block breaking.
     */
    @EventBusSubscriber
    final class BreakHandler {
        /**
         * The block each player last started or continued mining, and the face they mined it from. Mining happens on
         * the block and face the client sends, which is not always the block the player's eyes are looking at (such as
         * in VR, where players mine with their hands).
         */
        private static final Map<Player, MinedFace> MINED_FACES = Collections.synchronizedMap(new WeakHashMap<>());

        private record MinedFace(BlockPos pos, Direction face) {}

        private BreakHandler() {
        }

        @SubscribeEvent
        public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
            if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.ABORT && event.getFace() != null) {
                MINED_FACES.put(event.getEntity(), new MinedFace(event.getPos().immutable(), event.getFace()));
            }
        }

        /**
         * Gets the face the player is mining the block at {@code pos} from, or null if the player is not mining that
         * block (it is being broken by something else, like another mod's area mining).
         */
        @Nullable
        static Direction getMinedFace(IAoeTool tool, Level level, Player player, BlockPos pos) {
            MinedFace mined = MINED_FACES.get(player);
            if (mined != null && mined.pos().equals(pos)) {
                return mined.face();
            }
            // No mining info (should be rare). Fall back to the block the player is looking at.
            HitResult hitResult = tool.rayTraceBlocks(level, player);
            if (hitResult instanceof BlockHitResult blockHitResult
                    && hitResult.getType() == HitResult.Type.BLOCK
                    && blockHitResult.getBlockPos().equals(pos)) {
                return blockHitResult.getDirection();
            }
            return null;
        }

        // This will make block breaking speed match that of the hardest block being mined, rather than the targeted one
        @SubscribeEvent
        public static void onBreakSpeedEvent(PlayerEvent.BreakSpeed event) {
            if (event.getPosition().isEmpty()) return;

            Player player = event.getEntity();
            ItemStack tool = player.getMainHandItem();
            if (!(tool.getItem() instanceof IAoeTool aoeToolItem)) return;

            BlockState state = event.getState();
            if (!aoeToolItem.isEffectiveOnBlock(tool, state, player)) return;

            Level level = player.level();
            BlockPos pos = event.getPosition().get();

            Direction face = getMinedFace(aoeToolItem, level, player, pos);
            if (face == null) return;

            List<BlockPos> extraBlocks = aoeToolItem.getExtraBlocks(level, pos, face, player, tool);
            if (extraBlocks.isEmpty()) {
                // Single block breaking, give it a speed boost
                event.setNewSpeed(event.getNewSpeed() * 1.5f);
                return;
            }

            float targetBlockHardness = state.getDestroySpeed(level, pos);
            float maxHardness = targetBlockHardness;
            for (BlockPos otherPos : extraBlocks) {
                BlockState otherState = level.getBlockState(otherPos);
                float hardness = otherState.getDestroySpeed(level, otherPos);
                if (hardness > maxHardness) {
                    maxHardness = hardness;
                }
            }

            if (!MathUtils.floatsEqual(targetBlockHardness, maxHardness)) {
                event.setNewSpeed(event.getNewSpeed() * targetBlockHardness / maxHardness);
            }
        }

        // Handles the actual breaking of multiple blocks with AOE tools
        @SubscribeEvent
        public static void onBlockBreakEvent(BreakBlockEvent event) {
            var player = event.getPlayer();
            if (!(player instanceof ServerPlayer)) return;

            var tool = player.getMainHandItem();
            if (!(tool.getItem() instanceof IAoeTool aoeToolItem)) return;

            var level = player.level();
            if (level.isClientSide()) return;

            var pos = event.getPos();

            // Only break extra blocks around the block the player is mining. Blocks broken by other mods (such as
            // another mod's area mining) must not start a new area, or each break would start more.
            Direction side = getMinedFace(aoeToolItem, level, player, pos);
            BlockState stateOriginal = level.getBlockState(pos);

            if (side != null && aoeToolItem.isEffectiveOnBlock(tool, stateOriginal, player)) {
                List<BlockPos> extraBlocks = aoeToolItem.getExtraBlocks(level, pos, side, player, tool);

                for (BlockPos extraPos : extraBlocks) {
                    BlockState extraState = level.getBlockState(extraPos);
                    //noinspection deprecation
                    if (!level.hasChunkAt(extraPos) || !player.mayUseItemAt(extraPos, side, tool) || !(extraState.canHarvestBlock(level, extraPos, player)))
                        continue;

                    var extraBlock = extraState.getBlock();
                    if (player.getAbilities().instabuild) {
                        if (extraState.onDestroyedByPlayer(level, extraPos, player, tool, true, extraState.getFluidState()))
                            extraBlock.destroy(level, extraPos, extraState);
                    } else {
                        BlockEntity blockEntity = level.getBlockEntity(extraPos);
                        int xp = extraState.getExpDrop(level, extraPos, blockEntity, player, tool);
                        tool.getItem().mineBlock(tool, level, extraState, extraPos, player);

                        if (extraState.onDestroyedByPlayer(level, extraPos, player, tool, true, extraState.getFluidState())) {
                            extraBlock.destroy(level, extraPos, extraState);
                            extraBlock.playerDestroy((ServerLevel) level, (ServerPlayer) player, extraPos, extraState, blockEntity, tool);
                            extraBlock.popExperience((ServerLevel) level, extraPos, xp);
                        }
                    }

                    ((ServerPlayer) player).connection.send(new ClientboundBlockUpdatePacket(level, extraPos));
                }
            }
        }

        /**
         * Determine if the blocks are similar enough to be considered the same. This depends on the
         * match mode configs. STRICT will only match the same block (ignoring exact state),
         * MODERATE will break anything with the same or lower harvest level (except level -1 and 0
         * blocks will still break together regardless of which is targeted), and LOOSE will match
         * anything.
         *
         * @return True if the blocks are the same (equal) or similar, false otherwise
         */
        static boolean areBlocksSimilar(BlockState state1, BlockState state2) {
            Block block1 = state1.getBlock();
            Block block2 = state2.getBlock();
            boolean isOre1 = isOre(state1);
            boolean isOre2 = isOre(state2);
            MatchMode mode = isOre1 && isOre2
                    ? Config.Common.matchModeOres.get()
                    : Config.Common.matchModeStandard.get();

            if (mode == MatchMode.LOOSE || block1 == block2)
                return true;

            if (mode == MatchMode.STRICT || (!isOre1 && isOre2))
                return false;

            // Otherwise, anything with same or lower harvest level should be okay
            int level1 = guessHarvestLevel(state1);
            int level2 = guessHarvestLevel(state2);
            return level1 >= level2 || level2 == 0;
        }

        private static boolean isOre(BlockState state) {
            // TODO: Add a tag specifically for hammers to filter blocks they consider "ores"?
            return state.is(Tags.BlockItems.ORES.block());
        }

        private static int guessHarvestLevel(BlockState state) {
            if (state.is(Tags.Blocks.NEEDS_NETHERITE_TOOL)) return 4;
            if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) return 3;
            if (state.is(BlockTags.NEEDS_IRON_TOOL)) return 2;
            if (state.is(BlockTags.NEEDS_STONE_TOOL)) return 1;
            return 0;
        }
    }
}
