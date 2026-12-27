package net.silentchaos512.gear.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.gear.trait.Trait;
import net.silentchaos512.gear.item.gear.GearElytraItem;
import net.silentchaos512.gear.util.TraitHelper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class CuriosCompat {
    private CuriosCompat() {}

    public static int getHighestTraitLevel(LivingEntity entity, DataResource<Trait> trait) {
        AtomicInteger max = new AtomicInteger();
        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            inventory.getCurios().forEach((identifier, slotInventory) -> {
                var stacks = slotInventory.getStacks();
                for (int i = 0; i < stacks.getSlots(); ++i) {
                    var stack = stacks.getStackInSlot(i);
                    if (stack.getItem() instanceof GearItem) {
                        max.set(Math.max(max.get(), TraitHelper.getTraitLevel(stack, trait)));
                    }
                }
            });
        });
        return max.get();
    }

    /**
     * Gets the Silent Gear elytra worn in a Curios slot, unless the player has hidden that slot.
     */
    public static ItemStack getVisibleElytra(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .map(inventory -> inventory.findCurios(stack -> stack.getItem() instanceof GearElytraItem))
                .orElse(List.of())
                .stream()
                .filter(slot -> slot.slotContext().visible())
                .map(SlotResult::stack)
                .findFirst()
                .orElse(ItemStack.EMPTY);
    }

    public static Collection<ItemStack> getEquippedCurios(LivingEntity entity) {
        Collection<ItemStack> ret = new ArrayList<>();

        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            inventory.getCurios().forEach((identifier, slotInventory) -> {
                var stacks = slotInventory.getStacks();
                for (int i = 0; i < stacks.getSlots(); ++i) {
                    var stack = stacks.getStackInSlot(i);
                    if (stack.getItem() instanceof GearItem) {
                        ret.add(stack);
                    }
                }
            });
        });

        return ret;
    }

    public static void registerEventHandlers(IEventBus modEventBus) {
        modEventBus.addListener(CurioGearItemCapability::registerCapabilities);
    }
}
