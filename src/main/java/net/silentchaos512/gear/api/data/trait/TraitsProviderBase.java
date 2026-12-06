package net.silentchaos512.gear.api.data.trait;

import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public abstract class TraitsProviderBase implements DataProvider {
    protected final DataGenerator generator;
    protected final String modId;

    public TraitsProviderBase(DataGenerator generator, String modId) {
        this.generator = generator;
        this.modId = modId;
    }

    @SuppressWarnings({"OverlyLongMethod", "MethodMayBeStatic"})
    public abstract Collection<TraitBuilder> getTraits();

    @Override
    public @NotNull String getName() {
        return "Silent Gear Traits: " + modId;
    }

    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        Path outputFolder = this.generator.getPackOutput().getOutputFolder();
        Set<ResourceLocation> set = Sets.newHashSet();
        List<CompletableFuture<?>> list = new ArrayList<>();

        this.getTraits().forEach(builder -> {
            ResourceLocation id = builder.getTrait().getId();
            if (!set.add(id)) {
                throw new IllegalStateException("Duplicate trait: " + id);
            }
            Path path = outputFolder.resolve(String.format("data/%s/silentgear_traits/%s.json", id.getNamespace(), id.getPath()));
            JsonElement json = builder.serialize();
            sortEffectCures(json);
            list.add(DataProvider.saveStable(cache, json, path));
        });

        return CompletableFuture.allOf(list.toArray(new CompletableFuture[0]));
    }

    /**
     * NeoForge writes effect cures from a hash set whose order changes between runs, so sort them to keep the
     * generated files stable (#914).
     */
    private static void sortEffectCures(JsonElement json) {
        if (json instanceof JsonObject object) {
            for (var entry : object.entrySet()) {
                if ("neoforge:cures".equals(entry.getKey()) && entry.getValue() instanceof JsonArray array) {
                    List<JsonElement> sorted = new ArrayList<>(array.asList());
                    sorted.sort(Comparator.comparing(JsonElement::toString));
                    JsonArray sortedArray = new JsonArray();
                    sorted.forEach(sortedArray::add);
                    entry.setValue(sortedArray);
                } else {
                    sortEffectCures(entry.getValue());
                }
            }
        } else if (json instanceof JsonArray array) {
            array.forEach(TraitsProviderBase::sortEffectCures);
        }
    }
}
