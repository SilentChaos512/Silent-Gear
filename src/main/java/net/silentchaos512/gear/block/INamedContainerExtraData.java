package net.silentchaos512.gear.block;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface INamedContainerExtraData extends MenuProvider {
    void encodeExtraData(FriendlyByteBuf buffer);

    @Override
    default void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        encodeExtraData(buffer);
    }
}
