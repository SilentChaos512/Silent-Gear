package net.silentchaos512.gear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.util.IAoeTool;

/**
 * Outlines every block an AOE tool (hammer, excavator) would break, not only the targeted block.
 */
@EventBusSubscriber(modid = SilentGear.MOD_ID, value = Dist.CLIENT)
public final class AoeOutlineRenderer {
    private AoeOutlineRenderer() {}

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        LocalPlayer player = Minecraft.getInstance().player;
        var level = Minecraft.getInstance().level;
        if (player == null || level == null) return;

        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof IAoeTool aoeTool)) return;

        var target = event.getTarget();
        var extraBlocks = aoeTool.getExtraBlocks(level, target.getBlockPos(), target.getDirection(), player, tool);
        if (extraBlocks.isEmpty()) return;

        // Same style as the vanilla outline of the targeted block, which still renders normally
        PoseStack poseStack = event.getPoseStack();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        Vec3 cameraPos = event.getCamera().getPosition();
        CollisionContext context = CollisionContext.of(event.getCamera().getEntity());

        for (BlockPos pos : extraBlocks) {
            VoxelShape shape = level.getBlockState(pos).getShape(level, pos, context);
            if (!shape.isEmpty()) {
                renderShape(poseStack, consumer, shape, pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
            }
        }
    }

    private static void renderShape(PoseStack poseStack, VertexConsumer consumer, VoxelShape shape, double x, double y, double z) {
        PoseStack.Pose pose = poseStack.last();
        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float dx = (float) (x2 - x1);
            float dy = (float) (y2 - y1);
            float dz = (float) (z2 - z1);
            float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= length;
            dy /= length;
            dz /= length;
            consumer.addVertex(pose, (float) (x1 + x), (float) (y1 + y), (float) (z1 + z))
                    .setColor(0f, 0f, 0f, 0.4f)
                    .setNormal(pose, dx, dy, dz);
            consumer.addVertex(pose, (float) (x2 + x), (float) (y2 + y), (float) (z2 + z))
                    .setColor(0f, 0f, 0f, 0.4f)
                    .setNormal(pose, dx, dy, dz);
        });
    }
}
