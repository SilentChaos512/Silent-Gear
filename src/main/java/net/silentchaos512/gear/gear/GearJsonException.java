package net.silentchaos512.gear.gear;

import net.minecraft.resources.Identifier;
import net.silentchaos512.lib.resource.DataResourceException;

public class GearJsonException extends DataResourceException {
    public GearJsonException(Identifier resourceName, String packName, Throwable cause) {
        super(resourceName, packName, cause);
    }
}
