package net.silentchaos512.gear.data.client;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.client.renderer.item.GearBrokenProperty;
import net.silentchaos512.gear.client.setup.SgItemTintSources;
import net.silentchaos512.gear.item.GearItemSet;
import net.silentchaos512.gear.setup.SgRegistries;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class GearItemModelBuilder {
    private static final List<TextureSlot> TEXTURE_SLOTS = List.of(
            TextureSlot.LAYER0,
            TextureSlot.LAYER1,
            TextureSlot.LAYER2,
            ModItemModelProvider.ExtraSlots.LAYER3,
            ModItemModelProvider.ExtraSlots.LAYER4,
            ModItemModelProvider.ExtraSlots.LAYER5
    );
    private static final List<ModelTemplate> MODEL_TEMPLATES = List.of(
            ModelTemplates.FLAT_HANDHELD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.TWO_LAYERED_HANDHELD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.THREE_LAYERED_HANDHELD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.FOUR_LAYERED_HANDHELD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.FIVE_LAYERED_HANDHELD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.SIX_LAYERED_HANDHELD_ITEM
    );
    private static final List<ModelTemplate> ROD_MODEL_TEMPLATES = List.of(
            ModelTemplates.FLAT_HANDHELD_ROD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.TWO_LAYERED_HANDHELD_ROD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.THREE_LAYERED_HANDHELD_ROD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.FOUR_LAYERED_HANDHELD_ROD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.FIVE_LAYERED_HANDHELD_ROD_ITEM,
            ModItemModelProvider.ExtraModelTemplates.SIX_LAYERED_HANDHELD_ROD_ITEM
    );

    private final GearItemSet<? extends GearItem> itemSet;
    private final Identifier typeKey;
    private final Map<PartType, Identifier> layers = new LinkedHashMap<>();
    private final Map<PartType, ItemTintSource> tints = new HashMap<>();
    private final Function<Integer, ModelTemplate> modelTemplateGetter;
    private final List<ConditionalTextures> conditions = new ArrayList<>();

    private record ConditionalTextures(ConditionalItemModelProperty condition, String modelSuffix, Map<PartType, Identifier> layers, @Nullable ModelTemplate template) {}

    public GearItemModelBuilder(GearItemSet<? extends GearItem> itemSet, Function<Integer, ModelTemplate> modelTemplateGetter) {
        this.itemSet = itemSet;
        this.typeKey = Objects.requireNonNull(SgRegistries.GEAR_TYPE.getKey(this.itemSet.type()));
        this.modelTemplateGetter = modelTemplateGetter;
    }

    public static GearItemModelBuilder handheldItem(GearItemSet<? extends GearItem> itemSet) {
        return new GearItemModelBuilder(itemSet, MODEL_TEMPLATES::get);
    }

    public static GearItemModelBuilder handheldRodItem(GearItemSet<? extends GearItem> itemSet) {
        return new GearItemModelBuilder(itemSet, ROD_MODEL_TEMPLATES::get);
    }

    public static GearItemModelBuilder unique(GearItemSet<? extends GearItem> itemSet, Function<Integer, ModelTemplate> layerCountToModelTemplate) {
        return new GearItemModelBuilder(itemSet, layerCountToModelTemplate);
    }

    public GearItemModelBuilder simpleLayer(Supplier<PartType> partType, String texturePath) {
        var texture = Identifier.fromNamespaceAndPath(this.typeKey.getNamespace(), "item/" + this.typeKey.getPath() + "/" + texturePath);
        this.layers.put(partType.get(), texture);
        return this;
    }

    public GearItemModelBuilder tintedLayer(Supplier<PartType> partType, String texturePath) {
        var texture = Identifier.fromNamespaceAndPath(this.typeKey.getNamespace(), "item/" + this.typeKey.getPath() + "/" + texturePath);
        this.layers.put(partType.get(), texture);
        this.tints.put(partType.get(), SgItemTintSources.gearPartColor(partType));
        return this;
    }

    /**
     * Adds another model, used while the condition is true (like a fishing rod being cast or gear being broken). It has
     * the same layers and tints, but the given layers use other textures, relative to this gear type's texture folder.
     * Conditions added later take priority over earlier ones.
     */
    public GearItemModelBuilder withConditionalTextures(ConditionalItemModelProperty condition, String modelSuffix, Map<? extends Supplier<PartType>, String> texturePaths) {
        Map<PartType, Identifier> conditionLayers = new HashMap<>();
        texturePaths.forEach((partType, path) -> {
            if (!this.layers.containsKey(partType.get())) {
                throw new IllegalStateException("No " + partType.get() + " layer to replace in " + this.typeKey);
            }
            conditionLayers.put(partType.get(), texture(path));
        });
        this.conditions.add(new ConditionalTextures(condition, modelSuffix, conditionLayers, null));
        return this;
    }

    /**
     * Adds another model with the same textures but a different template, such as one that is held differently. See
     * {@link #withConditionalTextures}.
     */
    public GearItemModelBuilder withConditionalModel(ConditionalItemModelProperty condition, String modelSuffix, ModelTemplate template) {
        this.conditions.add(new ConditionalTextures(condition, modelSuffix, Map.of(), template));
        return this;
    }

    /**
     * Shows the textures in this gear type's "broken" folder while the gear is broken.
     */
    public GearItemModelBuilder withBrokenTextures(Map<? extends Supplier<PartType>, String> texturePaths) {
        return withConditionalTextures(GearBrokenProperty.INSTANCE, "_broken", texturePaths);
    }

    private Identifier texture(String texturePath) {
        return Identifier.fromNamespaceAndPath(this.typeKey.getNamespace(), "item/" + this.typeKey.getPath() + "/" + texturePath);
    }

    public void generateModel(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
        if (this.layers.size() > TEXTURE_SLOTS.size()) {
            throw new IllegalStateException("Too many layers for gear model");
        }
        List<ItemTintSource> tintSourceList = new ArrayList<>();
        for (PartType partType : this.layers.keySet()) {
            tintSourceList.add(this.tints.getOrDefault(partType, ItemModelGenerators.BLANK_LAYER));
        }
        var tints = tintSourceList.toArray(new ItemTintSource[0]);
        var modelTemplate = this.modelTemplateGetter.apply(this.layers.size() - 1);

        Identifier modelKey = modelTemplate.create(this.itemSet.gearItem(), textureMapping(Map.of()), modelOutput);
        ItemModel.Unbaked itemModel = ItemModelUtils.tintedModel(modelKey, tints);

        for (ConditionalTextures conditional : this.conditions) {
            var conditionTemplate = conditional.template() != null ? conditional.template() : modelTemplate;
            Identifier conditionModelKey = conditionTemplate.create(ModelLocationUtils.getModelLocation(this.itemSet.gearItem(), conditional.modelSuffix()), textureMapping(conditional.layers()), modelOutput);
            itemModel = ItemModelUtils.conditional(conditional.condition(), ItemModelUtils.tintedModel(conditionModelKey, tints), itemModel);
        }
        itemModelOutput.accept(this.itemSet.gearItem(), itemModel);
    }

    private TextureMapping textureMapping(Map<PartType, Identifier> replacements) {
        var textureMapping = new TextureMapping();
        int i = 0;
        for (PartType partType : this.layers.keySet()) {
            textureMapping.put(TEXTURE_SLOTS.get(i), new Material(replacements.getOrDefault(partType, this.layers.get(partType))));
            i += 1;
        }
        return textureMapping;
    }
}
