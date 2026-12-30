package net.silentchaos512.gear.client.setup;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.block.alloymaker.screen.AlloyForgeScreen;
import net.silentchaos512.gear.block.alloymaker.screen.CrudeMixerScreen;
import net.silentchaos512.gear.block.alloymaker.screen.RecrystallizerScreen;
import net.silentchaos512.gear.block.alloymaker.screen.RefabricatorScreen;
import net.silentchaos512.gear.block.alloymaker.screen.SuperMixerScreen;
import net.silentchaos512.gear.block.charger.ChargerContainerScreen;
import net.silentchaos512.gear.block.grader.GraderScreen;
import net.silentchaos512.gear.block.press.MetalPressScreen;
import net.silentchaos512.gear.block.paintmixer.PaintMixerScreen;
import net.silentchaos512.gear.block.salvager.SalvagerScreen;
import net.silentchaos512.gear.client.color.item.GearPartColor;
import net.silentchaos512.gear.client.color.item.MaterialColor;
import net.silentchaos512.gear.client.color.item.PaintColor;
import net.silentchaos512.gear.client.renderer.GearTridentSpecialRenderer;
import net.silentchaos512.gear.client.renderer.blockentity.StoneAnvilRenderer;
import net.silentchaos512.gear.client.renderer.entity.GearArrowRenderer;
import net.silentchaos512.gear.client.renderer.entity.GearThrownTridentRenderer;
import net.silentchaos512.gear.client.renderer.item.BlowgunShootingProperty;
import net.silentchaos512.gear.client.renderer.item.GearBrokenProperty;
import net.silentchaos512.gear.client.renderer.item.GearPullProperty;
import net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerScreen;
import net.silentchaos512.gear.setup.SgBlockEntities;
import net.silentchaos512.gear.setup.SgEntities;
import net.silentchaos512.gear.setup.SgMenuTypes;

/**
 * Client-only registries. Minecraft 26.4 replaced NeoForge's client registration events (menu screens,
 * renderers, item model properties, tint sources, special model renderers) with vanilla client registries.
 */
public final class SgClientRegistries {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(SilentGear.MOD_ID);
    public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(SilentGear.MOD_ID);
    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(SilentGear.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ItemTintSource>> ITEM_TINT_SOURCES =
            DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, SilentGear.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT_PROPERTIES =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, SilentGear.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_PROPERTIES =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, SilentGear.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERERS =
            DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, SilentGear.MOD_ID);

    static {
        MENU_SCREENS.registerScreen(SgMenuTypes.CRUDE_MIXER, CrudeMixerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.MATERIAL_GRADER, GraderScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.METAL_ALLOYER, AlloyForgeScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.METAL_PRESS, MetalPressScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.PAINT_MIXER, PaintMixerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.RECRYSTALLIZER, RecrystallizerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.REFABRICATOR, RefabricatorScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.SALVAGER, SalvagerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.STARLIGHT_CHARGER, ChargerContainerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.SUPER_MIXER, SuperMixerScreen::new);
        MENU_SCREENS.registerScreen(SgMenuTypes.BLUEPRINT_BOOK, BlueprintBookContainerScreen::new);

        BLOCK_ENTITY_RENDERERS.registerRenderer(SgBlockEntities.STONE_ANVIL, StoneAnvilRenderer::new);

        ENTITY_RENDERERS.registerRenderer(SgEntities.ARROW, GearArrowRenderer::arrow);
        ENTITY_RENDERERS.registerRenderer(SgEntities.BULLET, ThrownItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SgEntities.DART, GearArrowRenderer::dart);
        ENTITY_RENDERERS.registerRenderer(SgEntities.FISHING_HOOK, FishingHookRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SgEntities.SLINGSHOT_PROJECTILE, ThrownItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SgEntities.TRIDENT_PROJECTILE, GearThrownTridentRenderer::new);

        ITEM_TINT_SOURCES.register("material", () -> MaterialColor.CODEC);
        ITEM_TINT_SOURCES.register("gear_part", () -> GearPartColor.CODEC);
        ITEM_TINT_SOURCES.register("paint_color", () -> PaintColor.CODEC);

        RANGE_SELECT_PROPERTIES.register("pull", () -> GearPullProperty.MAP_CODEC);
        CONDITIONAL_PROPERTIES.register("broken", () -> GearBrokenProperty.MAP_CODEC);
        CONDITIONAL_PROPERTIES.register("blowgun_shooting", () -> BlowgunShootingProperty.MAP_CODEC);

        SPECIAL_MODEL_RENDERERS.register("gear_trident", () -> GearTridentSpecialRenderer.Unbaked.MAP_CODEC);
    }

    private SgClientRegistries() {
        throw new IllegalAccessError("Utility class");
    }

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.register(modEventBus);
        BLOCK_ENTITY_RENDERERS.register(modEventBus);
        ENTITY_RENDERERS.register(modEventBus);
        ITEM_TINT_SOURCES.register(modEventBus);
        RANGE_SELECT_PROPERTIES.register(modEventBus);
        CONDITIONAL_PROPERTIES.register(modEventBus);
        SPECIAL_MODEL_RENDERERS.register(modEventBus);
    }
}
