package net.silentchaos512.gear.data.tags;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityTypeIds;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.setup.SgEntities;
import net.silentchaos512.gear.setup.SgTags;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Enchantments like Power only affect entities in this tag (#1011)
        tag(EntityTypeTags.ARROWS)
                .add(SgEntities.ARROW.get().builtInRegistryHolder().key())
                .add(SgEntities.BULLET.get().builtInRegistryHolder().key())
                .add(SgEntities.DART.get().builtInRegistryHolder().key())
                .add(SgEntities.SLINGSHOT_PROJECTILE.get().builtInRegistryHolder().key());
        tag(SgTags.EntityTypes.TRIDENTS)
                .add(EntityTypeIds.TRIDENT)
                .add(SgEntities.TRIDENT_PROJECTILE.get().builtInRegistryHolder().key());
    }
}
