package net.silentchaos512.gear.client.util;

import net.minecraft.world.item.ItemStack;

import java.util.function.ToIntBiFunction;

/**
 * Remembers the color of the item model layer that was asked for last. Minecraft asks for the color of every quad, and
 * a layer has one for each edge in its texture, but they are all the same color. Finding the color of gear is slow
 * enough that doing it for each quad lowers the frame rate (#724).
 * <p>
 * Colors are kept until the next frame at most, as the stack's data can change between frames.
 */
public final class LayerColorCache {
    private static volatile int frame;

    private final ToIntBiFunction<ItemStack, Integer> colorGetter;
    // Immutable, so this is safe even if another mod renders items on other threads
    private Entry last = new Entry(ItemStack.EMPTY, -1, -1, 0);

    public LayerColorCache(ToIntBiFunction<ItemStack, Integer> colorGetter) {
        this.colorGetter = colorGetter;
    }

    /**
     * Forgets all colors. Called at the start of each frame.
     */
    @SuppressWarnings("NonAtomicOperationOnVolatileField") // Only called by the render thread
    public static void nextFrame() {
        ++frame;
    }

    public int getColor(ItemStack stack, int layer) {
        int currentFrame = frame;
        Entry entry = this.last;
        if (entry.stack != stack || entry.layer != layer || entry.frame != currentFrame) {
            entry = new Entry(stack, layer, currentFrame, this.colorGetter.applyAsInt(stack, layer));
            this.last = entry;
        }
        return entry.color;
    }

    private record Entry(ItemStack stack, int layer, int frame, int color) {}
}
