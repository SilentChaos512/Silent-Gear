package net.silentchaos512.gear.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.SilentGear;

public class MaterialBookItem extends Item {
    public MaterialBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        // use() runs on both sides. On an integrated (LAN) server, PROXY is the client proxy,
        // so calling it server-side would open the book on the host's screen. See #960.
        if (level.isClientSide()) {
            SilentGear.PROXY.openMaterialBookScreen();
        }
        return InteractionResultHolder.success(player.getItemInHand(usedHand));
    }
}
