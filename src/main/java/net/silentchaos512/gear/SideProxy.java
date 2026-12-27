package net.silentchaos512.gear;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.block.SgContainerBlockEntity;
import net.silentchaos512.gear.block.paintmixer.PaintUtils;
import net.silentchaos512.gear.client.event.TooltipHandler;
import net.silentchaos512.gear.client.gui.book.MaterialBookScreen;
import net.silentchaos512.gear.client.renderer.entity.CurioElytraLayer;
import net.silentchaos512.gear.client.setup.SgClientRegistries;
import net.silentchaos512.gear.gear.material.MaterialSerializers;
import net.silentchaos512.gear.gear.part.CoreGearPart;
import net.silentchaos512.gear.gear.part.PartSerializers;
import net.silentchaos512.gear.item.CompoundPartItem;
import net.silentchaos512.gear.setup.*;
import net.silentchaos512.gear.setup.gear.*;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.lib.event.Greetings;
import net.silentchaos512.lib.event.InitialSpawnItems;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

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

        SgAttributes.ATTRIBUTES.register(modEventBus);
        SgBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        SgBlocks.BLOCKS.register(modEventBus);
        SgCreativeTabs.CREATIVE_TABS.register(modEventBus);
        SgCriteriaTriggers.TRIGGER_TYPES.register(modEventBus);
        SgDispenseBehaviors.TYPES.register(modEventBus);
        SgDataComponents.REGISTRAR.register(modEventBus);
        SgEntities.ENTITIES.register(modEventBus);
        SgIngredientTypes.REGISTRAR.register(modEventBus);
        SgItems.ITEMS.register(modEventBus);
        SgLoot.LOOT_CONDITIONS.register(modEventBus);
        SgLoot.LOOT_FUNCTIONS.register(modEventBus);
        SgLoot.LOOT_MODIFIERS.register(modEventBus);
        SgLoot.CONTEXT_INT_PROVIDER_TYPES.register(modEventBus);
        SgMenuTypes.MENU_TYPES.register(modEventBus);
        SgVillages.POINTS_OF_INTEREST.register(modEventBus);
        SgVillages.PROFESSIONS.register(modEventBus);
        SgRecipeBookCategories.RECIPE_BOOK_CATEGORIES.register(modEventBus);
        SgRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        SgRecipes.RECIPE_TYPES.register(modEventBus);
        SgSlotDisplayTypes.SLOT_DISPLAY_TYPES.register(modEventBus);
        SgSounds.REGISTRAR.register(modEventBus);

        modEventBus.addListener(SideProxy::commonSetup);
        modEventBus.addListener(SideProxy::registerCapabilities);
        modEventBus.addListener(SideProxy::registerCauldronInteractions);
        modEventBus.addListener(SideProxy::imcEnqueue);
        modEventBus.addListener(SideProxy::imcProcess);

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

        Greetings.addMessage(SideProxy::detectDataLoadingFailure);

    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        /*if (ModList.get().isLoaded(Const.CURIOS)) {
            event.register(CurioGearItemCapability.class);
        }*/

        // Let hoppers, pipes, and other mods insert into and extract from machines (#976)
        registerItemHandler(event, SgBlockEntities.ALLOY_FORGE);
        registerItemHandler(event, SgBlockEntities.MATERIAL_GRADER);
        registerItemHandler(event, SgBlockEntities.METAL_PRESS);
        registerItemHandler(event, SgBlockEntities.RECRYSTALLIZER);
        registerItemHandler(event, SgBlockEntities.REFABRICATOR);
        registerItemHandler(event, SgBlockEntities.SALVAGER);
        registerItemHandler(event, SgBlockEntities.STARLIGHT_CHARGER);
        registerItemHandler(event, SgBlockEntities.SUPER_MIXER);
        registerItemHandler(event, SgBlockEntities.CRUDE_MIXER);
        registerItemHandler(event, SgBlockEntities.PAINT_MIXER);
    }

    private static <T extends SgContainerBlockEntity> void registerItemHandler(RegisterCapabilitiesEvent event, Supplier<BlockEntityType<T>> type) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, type.get(), SgContainerBlockEntity::getItemHandler);
    }

    private static void registerCauldronInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        // Wash paint off gear and parts in a water cauldron
        var water = Identifier.withDefaultNamespace("water");
        SgItems.getItems(item -> item instanceof GearItem || item instanceof CompoundPartItem)
                .forEach(item -> event.register(water, item, PaintUtils::washPaintInCauldron));
    }

    private static void imcEnqueue(InterModEnqueueEvent event) {
    }

    private static void imcProcess(InterModProcessEvent event) {
    }

    private static void onTagsUpdated(TagsUpdatedEvent event) {
        // Tags decide which items many ingredients match, so the item lookups must be rebuilt
        SgRegistries.MATERIAL.clearItemLookup();
        SgRegistries.PART.clearItemLookup();
    }

    private static void onAddReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(SilentGear.getId("trait"), SgRegistries.TRAIT);
        event.addListener(SilentGear.getId("material"), SgRegistries.MATERIAL);
        event.addListener(SilentGear.getId("part"), SgRegistries.PART);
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

            SgClientRegistries.register(modEventBus);

            modEventBus.addListener(Client::clientSetup);
            modEventBus.addListener(Client::postSetup);

            if (ModList.get().isLoaded(Const.CURIOS)) {
                CurioElytraLayer.registerEventHandlers(modEventBus);
            }

            NeoForge.EVENT_BUS.register(TooltipHandler.INSTANCE);
            NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);

            if (SilentGear.isDevBuild()) {
                //NeoForge.EVENT_BUS.register(new DebugOverlay());
            }

            container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        private static void clientSetup(FMLClientSetupEvent event) {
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
            minecraft.execute(() -> minecraft.gui.setScreen(new MaterialBookScreen()));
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
