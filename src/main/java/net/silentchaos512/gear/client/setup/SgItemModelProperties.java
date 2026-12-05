package net.silentchaos512.gear.client.setup;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.client.renderer.item.GearPullProperty;

@EventBusSubscriber(value = Dist.CLIENT)
public class SgItemModelProperties {
    @SubscribeEvent
    public static void onRangeSelectProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(SilentGear.getId("pull"), GearPullProperty.MAP_CODEC);
    }
}
