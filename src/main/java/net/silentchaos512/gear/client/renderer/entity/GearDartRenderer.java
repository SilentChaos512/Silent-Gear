package net.silentchaos512.gear.client.renderer.entity;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.entity.projectile.GearDartEntity;

public class GearDartRenderer extends ArrowRenderer<GearDartEntity, ArrowRenderState> {
    private static final Identifier TEXTURE = SilentGear.getId("textures/entity/dart.png");

    public GearDartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState renderState) {
        return TEXTURE;
    }
}
