package net.silentchaos512.gear.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * First-person blocking for Silent Gear shields. Vanilla gives every blocking item that isn't a {@code ShieldItem} the
 * sword-blocking rotation, which turned the shield sideways. Shields only get the normal arm position, and the
 * {@code shield_blocking} model raises them (#970).
 */
public class GearShieldClientExtensions implements IClientItemExtensions {
    @Override
    public boolean applyCustomHandTransform(PoseStack poseStack, PlayerRenderState playerRenderState, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
        var avatar = playerRenderState.avatarRenderState;
        if (avatar == null) {
            return false;
        }
        InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(avatar.isUsingItem && playerRenderState.firstPersonHandsAndItems.useItemRemainingTicks > 0 && avatar.useItemHand == hand)) {
            return false;
        }
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(invert * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
        return true;
    }
}
