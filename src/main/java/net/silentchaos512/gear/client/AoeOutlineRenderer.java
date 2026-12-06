package net.silentchaos512.gear.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.util.IAoeTool;

import java.util.ArrayList;
import java.util.List;

/**
 * Outlines every block an AOE tool (hammer, excavator) would break, not only the targeted block.
 */
@EventBusSubscriber(modid = SilentGear.MOD_ID, value = Dist.CLIENT)
public final class AoeOutlineRenderer {
    private AoeOutlineRenderer() {}

    private record ExtraOutline(BlockPos pos, VoxelShape shape) {}

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof IAoeTool aoeTool)) return;

        var level = event.getLevel();
        var extraBlocks = aoeTool.getExtraBlocks(level, event.getBlockPos(), event.getHitResult().getDirection(), player, tool);
        if (extraBlocks.isEmpty()) return;

        // Extract the shapes now: the renderer must not hold on to the level
        List<ExtraOutline> outlines = new ArrayList<>(extraBlocks.size());
        for (BlockPos pos : extraBlocks) {
            VoxelShape shape = level.getBlockState(pos).getShape(level, pos, event.getCollisionContext());
            if (!shape.isEmpty()) {
                outlines.add(new ExtraOutline(pos.immutable(), shape));
            }
        }
        if (outlines.isEmpty()) return;

        boolean highContrast = event.isHighContrast();
        boolean translucent = event.isInTranslucentPass();

        event.addCustomRenderer((renderState, submitNodeCollector, poseStack, levelRenderState) -> {
            // Same style as the vanilla outline of the targeted block, which still renders normally
            var minecraft = Minecraft.getInstance();
            RenderType renderType;
            if (highContrast) {
                renderType = RenderTypes.linesDepthBias();
            } else if (minecraft.gameRenderer.useImprovedTransparency()) {
                renderType = RenderTypes.linesTranslucentNoDepthWrite();
            } else {
                renderType = RenderTypes.linesTranslucent();
            }
            int color = highContrast ? -11010079 : ARGB.black(102);
            float width = minecraft.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
            Vec3 cameraPos = levelRenderState.cameraRenderState.pos;

            for (ExtraOutline outline : outlines) {
                BlockPos pos = outline.pos();
                poseStack.pushPose();
                poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
                if (highContrast) {
                    submitNodeCollector.submitShapeOutline(poseStack, outline.shape(), RenderTypes.secondaryBlockOutline(), -16777216, 7.0F, translucent);
                }
                submitNodeCollector.submitShapeOutline(poseStack, outline.shape(), renderType, color, width, translucent);
                poseStack.popPose();
            }
            return false;
        });
    }
}
