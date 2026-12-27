package net.silentchaos512.gear.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ElytraItem;
import net.neoforged.fml.ModList;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.client.util.GearColorUtils;
import net.silentchaos512.gear.compat.curios.CuriosCompat;
import net.silentchaos512.gear.item.gear.GearElytraItem;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.setup.gear.PartTypes;

/**
 * Draws Silent Gear elytra on entities, tinted with the wings' material. Vanilla's elytra layer only draws vanilla
 * elytra (#675).
 */
public class GearElytraLayer<T extends LivingEntity, M extends EntityModel<T>> extends ElytraLayer<T, M> {
    private static final ResourceLocation TEXTURE = SilentGear.getId("textures/entity/elytra.png");

    private final ElytraModel<T> elytraModel;

    public GearElytraLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
        super(parent, modelSet);
        this.elytraModel = new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA));
    }

    /**
     * Gets the Silent Gear elytra to draw on the entity: worn in the chest slot, or else in a visible Curios slot.
     *
     * @return The elytra, or an empty stack if there are none to draw
     */
    public static ItemStack getVisibleElytra(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof GearElytraItem) {
            return chest;
        }
        // Don't draw a second pair over another mod's or vanilla's elytra
        if (!(chest.getItem() instanceof ElytraItem) && ModList.get().isLoaded(Const.CURIOS)) {
            return CuriosCompat.getVisibleElytra(entity);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean shouldRender(ItemStack stack, T entity) {
        return stack.getItem() instanceof GearElytraItem;
    }

    @Override
    public ResourceLocation getElytraTexture(ItemStack stack, T entity) {
        return TEXTURE;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = getVisibleElytra(entity);
        if (!shouldRender(stack, entity)) {
            return;
        }

        ResourceLocation texture = getElytraTexture(stack, entity);
        boolean tinted = true;
        if (entity instanceof AbstractClientPlayer player) {
            PlayerSkin skin = player.getSkin();
            if (skin.elytraTexture() != null) {
                texture = skin.elytraTexture();
                tinted = false;
            } else if (skin.capeTexture() != null && player.isModelPartShown(PlayerModelPart.CAPE)) {
                texture = skin.capeTexture();
                tinted = false;
            }
        }
        int color = tinted
                ? 0xFF000000 | GearColorUtils.getBlendedColorForPartInGear(stack, PartTypes.MAIN.get())
                : 0xFFFFFFFF;

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        this.getParentModel().copyPropertiesTo(this.elytraModel);
        this.elytraModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffer, RenderType.armorCutoutNoCull(texture), stack.hasFoil());
        this.elytraModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }
}
