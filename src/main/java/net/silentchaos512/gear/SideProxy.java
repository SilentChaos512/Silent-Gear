package net.silentchaos512.gear;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.silentchaos512.gear.client.ColorHandlers;
import net.silentchaos512.gear.client.event.ExtraBlockBreakHandler;
import net.silentchaos512.gear.client.event.GearHudOverlay;
import net.silentchaos512.gear.client.util.LayerColorCache;
import net.silentchaos512.gear.client.event.TooltipHandler;
import net.silentchaos512.gear.client.renderer.entity.GearElytraLayer;
import net.silentchaos512.gear.client.gui.book.MaterialBookScreen;
import net.silentchaos512.gear.client.util.ModItemModelProperties;
import net.silentchaos512.gear.gear.material.MaterialSerializers;
import net.silentchaos512.gear.gear.part.CoreGearPart;
import net.silentchaos512.gear.gear.part.PartSerializers;
import net.silentchaos512.gear.item.gear.GearShearsDispenseBehavior;
import net.silentchaos512.gear.setup.*;
import net.silentchaos512.gear.setup.gear.*;
import net.silentchaos512.gear.world.SgWorldFeatures;
import net.silentchaos512.lib.event.Greetings;
import net.silentchaos512.lib.event.InitialSpawnItems;

import javax.annotation.Nullable;
import java.util.List;

class SideProxy implements IProxy {
    @Nullable
    private static MinecraftServer server;
    @Nullable
    private static CreativeModeTab creativeModeTab;

    SideProxy(IEventBus modEventBus) {
        GearProperties.REGISTRAR.register(modEventBus);
        GearTypes.REGISTRAR.register(modEventBus);
        PartTypes.REGISTRAR.register(modEventBus);
        TraitEffectTypes.REGISTRAR.register(modEventBus);
        MaterialModifiers.REGISTRAR.register(modEventBus);
        MaterialSerializers.REGISTRAR.register(modEventBus);
        PartSerializers.REGISTRAR.register(modEventBus);
        TraitConditions.REGISTRAR.register(modEventBus);

        SgArmorMaterials.REGISTRAR.register(modEventBus);
        SgBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        SgBlocks.BLOCKS.register(modEventBus);
        SgCreativeTabs.CREATIVE_TABS.register(modEventBus);
        SgCriteriaTriggers.TRIGGER_TYPES.register(modEventBus);
        SgDataComponents.REGISTRAR.register(modEventBus);
        SgEntities.ENTITIES.register(modEventBus);
        SgIngredientTypes.REGISTRAR.register(modEventBus);
        SgItems.ITEMS.register(modEventBus);
        SgLoot.LOOT_CONDITIONS.register(modEventBus);
        SgLoot.LOOT_FUNCTIONS.register(modEventBus);
        SgLoot.LOOT_MODIFIERS.register(modEventBus);
        SgMenuTypes.MENU_TYPES.register(modEventBus);
        SgVillages.POINTS_OF_INTEREST.register(modEventBus);
        SgVillages.PROFESSIONS.register(modEventBus);
        SgRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        SgRecipes.RECIPE_TYPES.register(modEventBus);
        SgSounds.REGISTRAR.register(modEventBus);

        modEventBus.addListener(SgWorldFeatures::registerFeatures);
        modEventBus.addListener(SideProxy::commonSetup);
        modEventBus.addListener(SideProxy::registerCapabilities);
        modEventBus.addListener(SideProxy::imcEnqueue);
        modEventBus.addListener(SideProxy::imcProcess);

//        modEventBus.addGenericListener(ItemStat.class, ItemStats::registerStats);

        NeoForge.EVENT_BUS.addListener(SgCommands::registerAll);
        NeoForge.EVENT_BUS.addListener(SideProxy::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(SideProxy::onTagsUpdated);
        NeoForge.EVENT_BUS.addListener(SideProxy::serverStarted);
        NeoForge.EVENT_BUS.addListener(SideProxy::serverStopping);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        InitialSpawnItems.add(SilentGear.getId("starter_blueprints"), p -> {
            if (Config.Common.isLoaded() && Config.Common.spawnWithStarterBlueprints.get()) {
                return List.of(SgItems.BLUEPRINT_PACKAGE.toStack());
            }
            return List.of();
        });
        InitialSpawnItems.add(SilentGear.getId("material_book"), p -> {
            if (Config.Common.isLoaded() && Config.Common.spawnWithMaterialBook.get()) {
                return List.of(SgItems.MATERIAL_BOOK.toStack());
            }
            return List.of();
        });

        NerfedGear.init();

        Greetings.addMessage(SideProxy::detectDataLoadingFailure);

        // Dispensers only know how to use vanilla shears (#938)
        event.enqueueWork(() -> DispenserBlock.registerBehavior(GearItemSets.SHEARS.gearItem(), new GearShearsDispenseBehavior()));
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        /*if (ModList.get().isLoaded(Const.CURIOS)) {
            event.register(CurioGearItemCapability.class);
        }*/

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.ALLOY_FORGE.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.MATERIAL_GRADER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.METAL_PRESS.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.RECRYSTALLIZER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.REFABRICATOR.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.SALVAGER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.STARLIGHT_CHARGER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.SUPER_MIXER.get(), (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SgBlockEntities.CRUDE_MIXER.get(), (be, side) -> be.getItemHandler());
    }

    private static void imcEnqueue(InterModEnqueueEvent event) {
    }

    private static void imcProcess(InterModProcessEvent event) {
    }

    private static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(SgRegistries.TRAIT);
        event.addListener(SgRegistries.MATERIAL);
        event.addListener(SgRegistries.PART);
    }

    private static void onTagsUpdated(TagsUpdatedEvent event) {
        // Tags decide which items many ingredients match, so the item lookups must be rebuilt
        SgRegistries.MATERIAL.clearItemLookup();
        SgRegistries.PART.clearItemLookup();
    }

    private static void serverStarted(ServerStartedEvent event) {
        server = event.getServer();
        SilentGear.LOGGER.info("Traits loaded: {}", SgRegistries.TRAIT.stream().count());
        SilentGear.LOGGER.info("Parts loaded: {}", SgRegistries.PART.stream().count());
        SilentGear.LOGGER.info("- Compound: {}", SgRegistries.PART.stream()
                .filter(part -> part instanceof CoreGearPart).count());
        SilentGear.LOGGER.info("- Simple: {}", SgRegistries.PART.stream()
                .filter(part -> !(part instanceof CoreGearPart)).count());
        SilentGear.LOGGER.info("Materials loaded: {}", SgRegistries.MATERIAL.stream().count());
        SilentGear.LOGGER.info("- Standard: {}", SgRegistries.MATERIAL.stream()
                .filter(mat -> mat.getSerializer() == MaterialSerializers.SIMPLE.get()).count());
    }

    private static void serverStopping(ServerStoppingEvent event) {
        server = null;
    }

    @Nullable
    @Override
    public Player getClientPlayer() {
        return null;
    }

    @Nullable
    @Override
    public Level getClientLevel() {
        return null;
    }

    @Override
    public boolean checkClientInstance() {
        return true;
    }

    @Override
    public boolean checkClientConnection() {
        return true;
    }

    @Nullable
    @Override
    public MinecraftServer getServer() {
        return server;
    }

    @Override
    public void openMaterialBookScreen() {
    }

    static class Client extends SideProxy {
        Client(IEventBus modEventBus, ModContainer container) {
            super(modEventBus);

            modEventBus.addListener(Client::clientSetup);
            modEventBus.addListener(Client::postSetup);
            modEventBus.addListener(ColorHandlers::onItemColors);
            modEventBus.addListener(Client::addElytraLayers);

            NeoForge.EVENT_BUS.register(ExtraBlockBreakHandler.INSTANCE);
            NeoForge.EVENT_BUS.register(new GearHudOverlay());
            NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre event) -> LayerColorCache.nextFrame());
            NeoForge.EVENT_BUS.register(TooltipHandler.INSTANCE);
            NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);

            if (SilentGear.isDevBuild()) {
                //NeoForge.EVENT_BUS.register(new DebugOverlay());
            }

            container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        private static void clientSetup(FMLClientSetupEvent event) {
            ModItemModelProperties.register(event);
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private static void addElytraLayers(EntityRenderersEvent.AddLayers event) {
            // Vanilla's elytra layer only renders vanilla elytra (#675)
            for (PlayerSkin.Model skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof LivingEntityRenderer renderer) {
                    renderer.addLayer(new GearElytraLayer(renderer, event.getEntityModels()));
                }
            }
        }

        private static void postSetup(FMLLoadCompleteEvent event) {
            /*EntityRenderDispatcher rendererManager = Minecraft.getInstance().getEntityRenderDispatcher();
            rendererManager.getSkinMap().values().forEach(renderer ->
                    renderer.addLayer(new GearElytraLayer<>(renderer)));*/
        }

        private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        }

        @Nullable
        @Override
        public Player getClientPlayer() {
            return Minecraft.getInstance().player;
        }

        @Nullable
        @Override
        public Level getClientLevel() {
            Minecraft mc = Minecraft.getInstance();
            //noinspection ConstantConditions -- mc can be null during runData and some other circumstances
            return mc != null ? mc.level : null;
        }

        @Override
        public boolean checkClientInstance() {
            //noinspection ConstantConditions -- mc can be null during runData and some other circumstances
            return Minecraft.getInstance() != null;
        }

        @Override
        public boolean checkClientConnection() {
            Minecraft mc = Minecraft.getInstance();
            //noinspection ConstantConditions -- mc can be null during runData and some other circumstances
            return mc != null && mc.getConnection() != null;
        }

        @Override
        public void openMaterialBookScreen() {
            var minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.setScreen(new MaterialBookScreen()));
        }
    }

    static class Server extends SideProxy {
        Server(IEventBus modEventBus, ModContainer container) {
            super(modEventBus);

            modEventBus.addListener(this::serverSetup);
        }

        private void serverSetup(FMLDedicatedServerSetupEvent event) {
        }
    }

    @Nullable
    public static Component detectDataLoadingFailure(Player player) {
        // Check if parts/traits have loaded. If not, a mod has likely broken the data loading process.
        // We should inform the user and tell them what to look for in the log.
        if (SgRegistries.MATERIAL.keySet().isEmpty() || SgRegistries.PART.keySet().isEmpty() || SgRegistries.TRAIT.keySet().isEmpty()) {
            String msg = "Materials, parts, and/or traits have not loaded! This may be caused by a broken mod, even those not related to Silent Gear. Search your log for \"Failed to reload data packs\" to find the error.";
            SilentGear.LOGGER.error(msg);
            return Component.literal(msg);
        }
        return null;
    }
}
