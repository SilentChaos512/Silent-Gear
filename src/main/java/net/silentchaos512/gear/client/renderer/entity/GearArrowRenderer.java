package net.silentchaos512.gear.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.client.model.object.projectile.GearArrowModel;
import net.silentchaos512.gear.client.renderer.entity.state.GearArrowRenderState;
import net.silentchaos512.gear.entity.projectile.GearArrowEntity;

/**
 * Draws each part of an arrow or dart in its own color. This doesn't extend vanilla's {@code ArrowRenderer}, which can
 * only draw its own model in one color.
 */
public class GearArrowRenderer<T extends GearArrowEntity> extends EntityRenderer<T, GearArrowRenderState> {
    public static final Identifier ARROW_TEXTURE = SilentGear.getId("textures/entity/arrow.png");
    public static final Identifier DART_TEXTURE = SilentGear.getId("textures/entity/dart.png");

    private final ModelPart model;
    private final Identifier texture;

    private GearArrowRenderer(EntityRendererProvider.Context context, ModelPart model, Identifier texture) {
        super(context);
        this.model = model;
        this.texture = texture;
    }

    public static <T extends GearArrowEntity> GearArrowRenderer<T> arrow(EntityRendererProvider.Context context) {
        return new GearArrowRenderer<>(context, GearArrowModel.arrow(), ARROW_TEXTURE);
    }

    public static <T extends GearArrowEntity> GearArrowRenderer<T> dart(EntityRendererProvider.Context context) {
        return new GearArrowRenderer<>(context, GearArrowModel.dart(), DART_TEXTURE);
    }

    @Override
    public GearArrowRenderState createRenderState() {
        return new GearArrowRenderState();
    }

    @Override
    public void extractRenderState(T entity, GearArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.shake = entity.shakeTime - partialTick;
        state.rodColor = entity.getRodColor();
        state.tipColor = entity.getTipColor();
        state.fletchingColor = entity.getFletchingColor();
    }

    @Override
    public void submit(GearArrowRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot);
        if (state.shake > 0.0F) {
            // Wobbles after hitting a block
            poseStack.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 3.0F) * state.shake);
        }
        submitPart(GearArrowModel.ROD, state.rodColor, state, poseStack, submitNodeCollector);
        submitPart(GearArrowModel.TIP, state.tipColor, state, poseStack, submitNodeCollector);
        submitPart(GearArrowModel.FLETCHING, state.fletchingColor, state, poseStack, submitNodeCollector);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private void submitPart(String name, int color, GearArrowRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        // The render type draws both sides of each plane
        submitNodeCollector.submitModelPart(this.model.getChild(name), poseStack, RenderTypes.entityCutout(this.texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null, color, state.outlineColor);
    }
}
