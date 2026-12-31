package net.silentchaos512.gear.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.silentchaos512.gear.client.renderer.entity.state.ThrownWeaponRenderState;
import net.silentchaos512.gear.entity.projectile.ThrownWeapon;

/**
 * Draws the thrown item's own model, turning end over end, so new throwing weapons don't need an entity model.
 */
public class ThrownWeaponRenderer extends EntityRenderer<ThrownWeapon, ThrownWeaponRenderState> {
    private final ItemModelResolver itemModelResolver;

    public ThrownWeaponRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public ThrownWeaponRenderState createRenderState() {
        return new ThrownWeaponRenderState();
    }

    @Override
    public void extractRenderState(ThrownWeapon entity, ThrownWeaponRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.FIXED, entity);
        state.yRot = entity.getYRot(partialTick);
        state.spin = entity.getSpin(partialTick);
    }

    @Override
    public void submit(ThrownWeaponRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, state.yRot + 90f);
            poseStack.rotateDegrees(Axis.ZP, state.spin);
            state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
