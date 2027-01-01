package net.silentchaos512.gear.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TextUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A potion that a gear item has been dipped in, which affects the next few targets it hits. This is separate from the
 * item's parts, and is not related to the coating part type.
 *
 * @param potion The potion
 * @param hits   The number of hits left
 */
public record GearDip(PotionContents potion, int hits) {
    /**
     * Effects last for 1/8 of the potion's duration, the same as vanilla tipped arrows.
     */
    public static final float DURATION_SCALE = 0.125f;

    public static final Codec<GearDip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PotionContents.CODEC.fieldOf("potion").forGetter(GearDip::potion),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("hits", 1).forGetter(GearDip::hits)
    ).apply(instance, GearDip::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GearDip> STREAM_CODEC = StreamCodec.composite(
            PotionContents.STREAM_CODEC, GearDip::potion,
            ByteBufCodecs.VAR_INT, GearDip::hits,
            GearDip::new
    );

    /**
     * @return True for gear that hits things: tools, weapons, and projectiles. Not armor, curios, or shields. Slingshot
     * bullets can't be dipped either: dipped ammo is for bows and blowguns, but the slingshot itself can be dipped.
     */
    public static boolean canDip(ItemStack stack) {
        if (!(stack.getItem() instanceof GearItem item)) return false;
        GearType type = item.getGearType();
        if (type == GearTypes.BULLET.get()) return false;
        return isProjectile(stack) || type.matches(GearTypes.TOOL.get()) && !type.matches(GearTypes.SHIELD.get());
    }

    public static boolean isProjectile(ItemStack stack) {
        return stack.getItem() instanceof GearItem item && item.getGearType().matches(GearTypes.PROJECTILE.get());
    }

    /**
     * @return The number of hits the item gets from one dipping. Projectiles always get one.
     */
    public static int getMaxHits(ItemStack stack) {
        return isProjectile(stack) ? 1 : Config.Common.dippingHits.get();
    }

    @Nullable
    public static GearDip get(ItemStack stack) {
        return stack.get(SgDataComponents.DIP);
    }

    /**
     * Sets or removes the dip and updates the item's name to match. Nothing else about the item changes, so items
     * without a dip will stack with ones that were never dipped.
     */
    public static void set(ItemStack stack, @Nullable GearDip dip) {
        if (dip == null || dip.hits <= 0) {
            stack.remove(SgDataComponents.DIP);
        } else {
            stack.set(SgDataComponents.DIP, dip);
        }

        var construction = stack.get(SgDataComponents.GEAR_CONSTRUCTION);
        Component name = construction != null ? GearHelper.getItemName(stack, construction) : null;
        if (name != null) {
            stack.set(DataComponents.ITEM_NAME, TextUtil.networkStable(name));
        }
    }

    /**
     * Uses up one hit.
     */
    public static void useHit(ItemStack stack) {
        GearDip dip = get(stack);
        if (dip != null) {
            set(stack, new GearDip(dip.potion, dip.hits - 1));
        }
    }

    /**
     * @return The start of the item's name, such as "Poison-Dipped"
     */
    public Component getNamePrefix() {
        for (MobEffectInstance effect : this.potion.getAllEffects()) {
            return TextUtil.misc("dip.name", Component.translatable(effect.getDescriptionId()));
        }
        return Component.empty();
    }

    /**
     * @return Text with all effects and the number of hits left, such as "Poison (2 hits left)"
     */
    public Component getTooltip() {
        List<Component> effects = new ArrayList<>();
        boolean harmful = false;
        for (MobEffectInstance effect : this.potion.getAllEffects()) {
            effects.add(PotionContents.getPotionDescription(effect.getEffect(), effect.getAmplifier()));
            harmful |= !effect.getEffect().value().isBeneficial();
        }
        MutableComponent list = TextUtil.separatedList(effects);
        return TextUtil.misc(this.hits == 1 ? "dip.tooltip.one" : "dip.tooltip", list != null ? list : Component.empty(), this.hits)
                .withStyle(harmful ? ChatFormatting.RED : ChatFormatting.BLUE);
    }
}
