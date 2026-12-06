package net.silentchaos512.gear.util;

import net.minecraft.client.KeyMapping;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.silentchaos512.gear.Config;
import net.silentchaos512.lib.util.Color;

import javax.annotation.Nullable;
import java.util.Collection;

public final class TextUtil {
    private TextUtil() {throw new IllegalAccessError("Utility class");}

    public static MutableComponent translate(String prefix, String suffix) {
        return Component.translatable(prefix + ".silentgear." + suffix);
    }

    public static MutableComponent translate(String prefix, String suffix, Object... args) {
        return Component.translatable(prefix + ".silentgear." + suffix, args);
    }

    /**
     * Returns the text the way a client (or a stack sent back by one) will see it after it goes over the network.
     * The network codec turns plain text arguments of translations into strings, so an item component holding the
     * original text would no longer equal its synced copy, and storage mods could not find the item again (#889).
     */
    public static Component networkStable(Component text) {
        return ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, text)
                .flatMap(tag -> ComponentSerialization.CODEC.parse(NbtOps.INSTANCE, tag))
                .result()
                .orElse(text);
    }

    public static MutableComponent misc(String key, Object... args) {
        return translate("misc", key, args);
    }

    public static MutableComponent keyBinding(KeyMapping keyBinding) {
        return misc("key", keyBinding.getTranslatedKeyMessage());
    }

    public static MutableComponent withColor(MutableComponent text, int color) {
        return text.withStyle(text.getStyle().withColor(net.minecraft.network.chat.TextColor.fromRgb(color & 0xFFFFFF)));
    }

    public static MutableComponent withColor(MutableComponent text, Color color) {
        return withColor(text, color.getColor());
    }

    public static MutableComponent withColor(MutableComponent text, ChatFormatting color) {
        var textColor = net.minecraft.network.chat.TextColor.fromLegacyFormat(color);
        int colorCode = textColor != null ? textColor.getValue() : Color.VALUE_WHITE;
        return withColor(text, colorCode);
    }

    public static MutableComponent withOptionalColor(MutableComponent text, @Nullable Color color) {
        return color == null ? text : withColor(text, color);
    }

    public static MutableComponent withOptionalColor(MutableComponent text, Color color, boolean addColors) {
        if (addColors) {
            return TextUtil.withColor(text, color);
        }
        return text;
    }

    @Nullable
    public static MutableComponent separatedList(Collection<Component> list) {
        MutableComponent ret = null;
        for (Component c : list) {
            if (ret == null) {
                ret = c.copy();
            } else {
                ret.append(", ").append(c.copy());
            }
        }
        return ret;
    }

    public static void addWipText(Collection<Component> tooltip) {
        if (Config.Common.showWipText.get()) {
            tooltip.add(withColor(misc("wip"), ChatFormatting.RED));
        }
    }
}
