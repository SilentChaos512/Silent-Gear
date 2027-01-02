package net.silentchaos512.gear.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.silentchaos512.gear.item.gear.GearBlowgunItem;
import org.jspecify.annotations.Nullable;

/**
 * Raises a blowgun to the mouth when it shoots. In third person, the {@code blowgun_shooting} model also lines it up
 * with the player's view.
 */
public class BlowgunClientExtensions implements IClientItemExtensions {
    @Override
    public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return GearBlowgunItem.isShootAnimation(entity.getCurrentSwing(), hand) ? HumanoidModel.ArmPose.TOOT_HORN : null;
    }

    @Override
    public boolean applyCustomHandTransform(PoseStack poseStack, PlayerRenderState playerRenderState, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
        var avatar = playerRenderState.avatarRenderState;
        if (avatar == null) {
            return false;
        }
        InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!GearBlowgunItem.isShootAnimation(avatar.currentSwing, hand)) {
            return false;
        }
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        // Up quickly, then slowly back down. The equip progress is ignored, since it dips the item after each use.
        float raised = swingProcess < 0.2f
                ? Mth.sin(swingProcess / 0.2f * Mth.HALF_PI)
                : Mth.cos((swingProcess - 0.2f) / 0.8f * Mth.HALF_PI);
        poseStack.translate(invert * (0.56F - raised * 0.36F), -0.52F + raised * 0.12F, -0.72F + raised * 0.1F);
        poseStack.rotate(Axis.YP.rotationDegrees(invert * raised * -5F));
        return true;
    }
}
