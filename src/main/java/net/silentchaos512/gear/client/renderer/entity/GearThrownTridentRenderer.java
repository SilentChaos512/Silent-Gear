package net.silentchaos512.gear.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;
import net.silentchaos512.gear.Config;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.client.model.GearTridentModel;
import net.silentchaos512.gear.client.renderer.entity.state.GearTridentRenderState;
import net.silentchaos512.gear.entity.projectile.GearThrownTrident;

public class GearThrownTridentRenderer extends EntityRenderer<GearThrownTrident, GearTridentRenderState> {
    public static final Identifier TRIDENT_LOCATION = GearTridentModel.TEXTURE;
    private final GearTridentModel model;

    public GearThrownTridentRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = GearTridentModel.bakeModel();
    }

    @Override
    public GearTridentRenderState createRenderState() {
        return new GearTridentRenderState();
    }

    @Override
    public void extractRenderState(GearThrownTrident entity, GearTridentRenderState reusedState, float partialTick) {
        super.extractRenderState(entity, reusedState, partialTick);
        reusedState.rodColor = entity.getToolRodColor();
        reusedState.gripColor = entity.getGripColor();
        reusedState.spikesColor = entity.getSpikesColor();
        reusedState.tipColor = entity.getTipColor();
        reusedState.yRot = entity.getYRot(partialTick);
        reusedState.xRot = entity.getXRot(partialTick);
        reusedState.isFoil = entity.isFoil();
    }

    @Override
    public void submit(GearTridentRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
        // Glint is part of the render type as of 26.3
        RenderType renderType = state.isFoil && Config.Client.allowEnchantedEffect.get()
                ? RenderTypes.entitySolidGlint(TRIDENT_LOCATION)
                : this.model.renderType(TRIDENT_LOCATION);
        var root = this.model.root();
        submitPart(submitNodeCollector, root.getChild("tool_rod"), poseStack, renderType, state, state.rodColor);
        submitPart(submitNodeCollector, root.getChild("grip"), poseStack, renderType, state, state.gripColor);
        submitPart(submitNodeCollector, root.getChild("spikes"), poseStack, renderType, state, state.spikesColor);
        submitPart(submitNodeCollector, root.getChild("tip"), poseStack, renderType, state, state.tipColor);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void submitPart(SubmitNodeCollector submitNodeCollector, ModelPart part, PoseStack poseStack, RenderType renderType,
                                   GearTridentRenderState state, int color) {
        submitNodeCollector.submitModelPart(part, poseStack, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, color, state.outlineColor);
    }

    @Override
    protected AABB getBoundingBoxForCulling(GearThrownTrident entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(1.5);
    }

    public Identifier getTextureLocation(GearThrownTrident entity) {
        return TRIDENT_LOCATION;
    }
}
