package net.silentchaos512.gear.gear.part;

import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.part.GearPart;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.lib.resource.DataResourceManager;
import net.silentchaos512.gear.gear.PartJsonException;
import net.silentchaos512.gear.util.IngredientLookup;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public final class PartManager extends DataResourceManager<GearPart> {
    // Built when first needed, and rebuilt after reloads, syncs and tag updates
    private volatile IngredientLookup<GearPart> itemLookup = null;

    public PartManager() {
        super(
                PartSerializers.DISPATCH_CODEC,
                PartJsonException::new,
                "part",
                "silentgear_parts",
                "PartManager",
                SilentGear.LOGGER,
                SilentGear.MOD_NAME
        );
    }

    @Override
    public void attachExtraData(GearPart value, String packName, JsonObject json) {
        if (value instanceof AbstractGearPart gearPart) {
            gearPart.packName = packName;
        }
    }

    public List<GearPart> getPartsOfType(PartType type) {
        return stream()
                .filter(part -> part.getType() == type)
                .collect(Collectors.toList());
    }

    @Nullable
    public GearPart fromItem(ItemStack stack) {
        if (stack.isEmpty()) return null;

        // Same result as testing every part in order, but much faster with many parts
        return getItemLookup().find(stack);
    }

    private IngredientLookup<GearPart> getItemLookup() {
        // The map is replaced, not changed, when data is reloaded or synced, so the lookup is rebuilt then
        var map = copyOfMap();
        var current = this.itemLookup;
        if (current == null || !current.isFor(map)) {
            current = IngredientLookup.of(map, List.copyOf(map.values()), GearPart::getIngredient);
            this.itemLookup = current;
        }
        return current;
    }

    /**
     * Clears the item lookup, so it is rebuilt when next needed. Call this when tags change, since tags decide which
     * items many ingredients match.
     */
    public void clearItemLookup() {
        this.itemLookup = null;
    }
}
