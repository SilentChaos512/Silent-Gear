package net.silentchaos512.gear.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.util.ThrowingHelper;

/**
 * Shows the throws left in the top right of the item's icon, out of the way of the durability bar.
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = SilentGear.MOD_ID)
public final class ThrowsLeftDecorator implements IItemDecorator {
    private static final int COLOR = 0xFFFFFFFF;
    private static final int COLOR_EMPTY = 0xFFFF5555;

    private ThrowsLeftDecorator() {}

    @SubscribeEvent
    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
        // Any item can have the component, so this has to be on all of them
        var decorator = new ThrowsLeftDecorator();
        BuiltInRegistries.ITEM.forEach(item -> event.register(item, decorator));
    }

    @Override
    public void extractMainDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
    }

    @Override
    public void extractAfterDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        if (!stack.has(SgDataComponents.THROWABLE.get()) || !ThrowingHelper.isThrowable(stack)) return;

        int throwsLeft = ThrowingHelper.getThrowsLeft(stack);
        String text = Integer.toString(throwsLeft);
        graphics.text(font, text, x + 17 - font.width(text), y, throwsLeft > 0 ? COLOR : COLOR_EMPTY, true);
    }
}
