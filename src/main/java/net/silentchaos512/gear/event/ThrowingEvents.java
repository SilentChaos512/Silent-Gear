package net.silentchaos512.gear.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.ThrowingHelper;

/**
 * Makes throwing work on items from any mod. Throwing replaces what the item normally does when used in the air. Using
 * it on a block still tries the item's normal action first, so axes still strip logs. MixinItemStack sets the
 * use duration and animation.
 */
@EventBusSubscriber(modid = SilentGear.MOD_ID)
public final class ThrowingEvents {
    private ThrowingEvents() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!ThrowingHelper.isThrowable(stack)) return;

        Player player = event.getEntity();
        if (ThrowingHelper.canThrow(stack, player)) {
            player.startUsingItem(event.getHand());
            event.setCancellationResult(InteractionResult.CONSUME);
        } else {
            event.setCancellationResult(InteractionResult.FAIL);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onStopUsingItem(LivingEntityUseItemEvent.Stop event) {
        if (!(event.getEntity() instanceof Player player) || !ThrowingHelper.isThrowable(event.getItem())) return;

        // The item must not also do its own release action, like a bow shooting
        event.setCanceled(true);
        if (player.level() instanceof ServerLevel level) {
            int chargeTicks = ThrowingHelper.USE_DURATION - event.getDuration();
            ThrowingHelper.throwWeapon(level, player, player.getUsedItemHand(), event.getItem(), chargeTicks);
        }
    }

    /**
     * Repairs in an anvil give throws back: one for each material used, or all of them for combining two items.
     * {@link RepairHandler} does this for gear.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack output = event.getOutput();
        if (GearHelper.isGear(left) || !ThrowingHelper.isThrowable(left) || !ItemStack.isSameItem(left, output)) return;

        if (output.getDamageValue() < left.getDamageValue()) {
            boolean combining = ItemStack.isSameItem(left, event.getRight());
            ThrowingHelper.restoreThrows(output, combining ? Integer.MAX_VALUE : Math.max(1, event.getMaterialCost()));
        }
    }
}
