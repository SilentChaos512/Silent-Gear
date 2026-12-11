package net.silentchaos512.gear.client.setup;

import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.client.color.item.GearPartColor;
import net.silentchaos512.gear.client.color.item.MaterialColor;
import net.silentchaos512.gear.client.color.item.PaintColor;
import net.silentchaos512.gear.setup.SgRegistries;

import java.util.function.Supplier;

public class SgItemTintSources {
    public static MaterialColor blendedMaterialColor() {
        return MaterialColor.INSTANCE;
    }

    public static GearPartColor gearPartColor(Supplier<PartType> partType) {
        return new GearPartColor(SgRegistries.PART_TYPE.wrapAsHolder(partType.get()));
    }

    public static PaintColor paintedColor() {
        return PaintColor.INSTANCE;
    }
}
