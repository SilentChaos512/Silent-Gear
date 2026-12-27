package net.silentchaos512.gear.api.item;

import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.ProjectileHelper;

public interface GearRangedWeapon extends GearTool {
    default float getBaseDrawDelay(ItemStack stack) {
        return 20;
    }

    default float getDrawDelay(ItemStack stack) {
        float speed = GearData.getProperties(stack).getNumber(GearProperties.DRAW_SPEED);
        if (speed <= 0) speed = 1f;
        return getBaseDrawDelay(stack) / speed;
    }

    /**
     * The base damage of an arrow, before the weapon's ranged damage is added. See {@link ProjectileHelper}.
     *
     * @param ammo The arrow (or other ammo) item
     * @return The base damage of Silent Gear arrows, or that of a vanilla arrow for other items
     */
    default double getArrowDamage(ItemStack ammo) {
        if (GearHelper.isGear(ammo)) {
            return ProjectileHelper.getArrowBaseDamage(ammo);
        }
        return ProjectileHelper.VANILLA_ARROW_DAMAGE;
    }
}
