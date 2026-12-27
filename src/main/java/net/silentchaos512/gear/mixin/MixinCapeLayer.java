package net.silentchaos512.gear.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.silentchaos512.gear.client.renderer.entity.GearElytraLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the player's cape while Silent Gear elytra are drawn. Vanilla only does this for its own elytra (#859).
 */
@Mixin(CapeLayer.class)
public class MixinCapeLayer {
    @Inject(at = @At("HEAD"), method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", cancellable = true)
    private void hideCapeUnderElytra(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                                     float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch,
                                     CallbackInfo callback) {
        if (!GearElytraLayer.getVisibleElytra(player).isEmpty()) {
            callback.cancel();
        }
    }
}
