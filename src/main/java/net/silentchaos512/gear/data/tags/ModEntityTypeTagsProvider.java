package net.silentchaos512.gear.data.tags;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.setup.SgEntities;
import net.silentchaos512.gear.setup.SgTags;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class ModEntityTypeTagsProvider extends IntrinsicHolderTagsProvider<EntityType<?>> {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        //noinspection deprecation
        super(output, Registries.ENTITY_TYPE, lookupProvider, et -> et.builtInRegistryHolder().key(), SilentGear.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Enchantments like Power only affect entities in this tag (#1011)
        tag(EntityTypeTags.ARROWS)
                .add(SgEntities.ARROW.get());
        tag(SgTags.EntityTypes.TRIDENTS)
                .add(EntityType.TRIDENT)
                .add(SgEntities.TRIDENT_PROJECTILE.get());
    }
}
