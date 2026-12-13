package net.silentchaos512.gear.setup;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.block.alloymaker.AlloyMakerContainer;
import net.silentchaos512.gear.block.alloymaker.screen.*;
import net.silentchaos512.gear.block.charger.ChargerContainerMenu;
import net.silentchaos512.gear.block.grader.GraderContainer;
import net.silentchaos512.gear.block.paintmixer.PaintMixerMenu;
import net.silentchaos512.gear.block.press.MetalPressContainer;
import net.silentchaos512.gear.block.salvager.SalvagerContainer;
import net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerMenu;

import java.util.List;

public final class SgMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, SilentGear.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<GraderContainer>> MATERIAL_GRADER = register(
            "material_grader",
            GraderContainer::new
    );

    public static final DeferredHolder<MenuType<?>, MenuType<MetalPressContainer>> METAL_PRESS = register(
            "metal_press",
            MetalPressContainer::new
    );

    public static final DeferredHolder<MenuType<?>, MenuType<AlloyMakerContainer>> METAL_ALLOYER = register("metal_alloyer",
            (id, playerInventory, buffer) -> new AlloyMakerContainer(
                    getMetalAlloyer(),
                    id,
                    playerInventory,
                    buffer,
                    SgBlocks.ALLOY_FORGE.get().getCategories()
            )
    );

    public static final DeferredHolder<MenuType<?>, MenuType<AlloyMakerContainer>> RECRYSTALLIZER = register("recrystallizer",
            (id, playerInventory, buffer) -> new AlloyMakerContainer(
                    getRecrystallizer(),
                    id,
                    playerInventory,
                    buffer,
                    SgBlocks.RECRYSTALLIZER.get().getCategories()
            )
    );

    public static final DeferredHolder<MenuType<?>, MenuType<AlloyMakerContainer>> REFABRICATOR = register("refabricator",
            (id, playerInventory, buffer) -> new AlloyMakerContainer(
                    getRefabricator(),
                    id,
                    playerInventory,
                    buffer,
                    SgBlocks.REFABRICATOR.get().getCategories()
            )
    );

    public static final DeferredHolder<MenuType<?>, MenuType<AlloyMakerContainer>> CRUDE_MIXER = register(
            "crude_mixer",
            (id, playerInventory, buf) -> new AlloyMakerContainer(
                    getSuperMixer(),
                    id,
                    playerInventory,
                    buf,
                    List.of()
            )
    );

    public static final DeferredHolder<MenuType<?>, MenuType<AlloyMakerContainer>> SUPER_MIXER = register(
            "super_mixer",
            (id, playerInventory, buf) -> new AlloyMakerContainer(
                    getSuperMixer(),
                    id,
                    playerInventory,
                    buf,
                    List.of()
            )
    );

    public static final DeferredHolder<MenuType<?>, MenuType<PaintMixerMenu>> PAINT_MIXER = register(
            "paint_mixer",
            PaintMixerMenu::new
    );

    public static final DeferredHolder<MenuType<?>, MenuType<SalvagerContainer>> SALVAGER = register(
            "salvager",
            SalvagerContainer::new
    );

    public static final DeferredHolder<MenuType<?>, MenuType<ChargerContainerMenu>> STARLIGHT_CHARGER = register(
            "starlight_charger",
            ChargerContainerMenu::createStarlightCharger
    );

    public static final DeferredHolder<MenuType<?>, MenuType<BlueprintBookContainerMenu>> BLUEPRINT_BOOK = register(
            "blueprint_book",
            BlueprintBookContainerMenu::new
    );

    private SgMenuTypes() {
    }

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> register(String name, ExtendedMenuSupplier<T> factory) {
        return MENU_TYPES.register(name, () -> IMenuTypeExtension.create(factory));
    }

    private static MenuType<?> getMetalAlloyer() {
        return METAL_ALLOYER.get();
    }

    private static MenuType<?> getRecrystallizer() {
        return RECRYSTALLIZER.get();
    }

    private static MenuType<?> getRefabricator() {
        return REFABRICATOR.get();
    }

    private static MenuType<?> getSuperMixer() {
        return SUPER_MIXER.get();
    }
}
