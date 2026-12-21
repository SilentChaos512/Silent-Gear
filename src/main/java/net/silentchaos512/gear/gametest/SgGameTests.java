package net.silentchaos512.gear.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.block.SgContainerBlockEntity;
import net.silentchaos512.gear.block.alloymaker.AlloyMakerBlockEntity;
import net.silentchaos512.gear.block.salvager.SalvagerBlockEntity;
import net.silentchaos512.gear.crafting.recipe.alloy.MetalAlloyRecipe;
import net.silentchaos512.gear.crafting.recipe.salvage.SalvagingRecipe;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgBlocks;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearData;

import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Smoke tests run by {@code ./gradlew runGameTestServer}. Only registered in dev environments where NeoForge enables
 * game tests, so nothing here is loaded in production.
 */
public final class SgGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SilentGear.MOD_ID);

    private static final String MACHINES_WORK_WITH_PIPES = "machines_work_with_pipes";
    private static final String HOPPERS_ONLY_TAKE_SALVAGER_OUTPUT = "hoppers_only_take_salvager_output";
    private static final String MACHINE_PROGRESS_SURVIVES_AUTOMATION = "machine_progress_survives_automation";
    private static final String SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS = "salvager_stacks_output_without_loss";
    private static final String ALLOY_FORGE_OUTPUT_STACKS = "alloy_forge_output_stacks";
    private static final String UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED = "unsalvageable_materials_are_not_returned";

    static {
        TEST_FUNCTIONS.register(MACHINES_WORK_WITH_PIPES, () -> SgGameTests::machinesWorkWithPipes);
        TEST_FUNCTIONS.register(HOPPERS_ONLY_TAKE_SALVAGER_OUTPUT, () -> SgGameTests::hoppersOnlyTakeSalvagerOutput);
        TEST_FUNCTIONS.register(MACHINE_PROGRESS_SURVIVES_AUTOMATION, () -> SgGameTests::machineProgressSurvivesAutomation);
        TEST_FUNCTIONS.register(SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS, () -> SgGameTests::salvagerStacksOutputWithoutLoss);
        TEST_FUNCTIONS.register(ALLOY_FORGE_OUTPUT_STACKS, () -> SgGameTests::alloyForgeOutputStacks);
        TEST_FUNCTIONS.register(UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED, () -> SgGameTests::unsalvageableMaterialsAreNotReturned);
    }

    private SgGameTests() {}

    public static void register(IEventBus modEventBus) {
        if (!GameTestHooks.isGametestEnabled()) return;

        TEST_FUNCTIONS.register(modEventBus);
        modEventBus.addListener(SgGameTests::onRegisterGameTests);
    }

    private static void onRegisterGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                SilentGear.getId("default"),
                new TestEnvironmentDefinition.AllOf(List.of())
        );
        registerFunctionTest(event, environment, MACHINES_WORK_WITH_PIPES);
        registerFunctionTest(event, environment, HOPPERS_ONLY_TAKE_SALVAGER_OUTPUT);
        registerFunctionTest(event, environment, MACHINE_PROGRESS_SURVIVES_AUTOMATION);
        registerFunctionTest(event, environment, SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS);
        registerFunctionTest(event, environment, ALLOY_FORGE_OUTPUT_STACKS);
        registerFunctionTest(event, environment, UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED);
    }

    private static void registerFunctionTest(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment, String name) {
        Identifier id = SilentGear.getId(name);
        event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)
        ));
    }

    /**
     * #976: pipes and other mods must be able to insert into machine inputs and extract from machine outputs, but not
     * extract from inputs or insert into outputs.
     */
    private static void machinesWorkWithPipes(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        var handler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, salvager.getBlockPos(), Direction.UP);
        if (handler == null) {
            throw helper.assertionException("Salvager has no item handler for pipes");
        }

        ItemResource pickaxe = ItemResource.of(createGear(helper, GearItemSets.PICKAXE.gearItem()));
        try (var tx = Transaction.openRoot()) {
            if (handler.insert(1, pickaxe, 1, tx) != 0) {
                throw helper.assertionException("Pipes should not insert into salvager output slots");
            }
            if (handler.insert(0, pickaxe, 1, tx) != 1) {
                throw helper.assertionException("Pipes should insert gear into the salvager input slot");
            }
            tx.commit();
        }
        if (salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Inserted gear did not reach the salvager input slot");
        }

        salvager.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        try (var tx = Transaction.openRoot()) {
            if (handler.extract(0, pickaxe, 1, tx) != 0) {
                throw helper.assertionException("Pipes should not extract from the salvager input slot");
            }
            if (handler.extract(1, ItemResource.of(Items.IRON_INGOT), 3, tx) != 3) {
                throw helper.assertionException("Pipes should extract from salvager output slots");
            }
            tx.commit();
        }
        if (!salvager.getItem(1).isEmpty()) {
            throw helper.assertionException("Extracted items are still in the salvager output slot");
        }
        helper.succeed();
    }

    /**
     * #1032: a hopper under the salvager must only take salvaged items out of the output slots, never the item waiting
     * in the input slot.
     */
    private static void hoppersOnlyTakeSalvagerOutput(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        BlockPos hopperPos = new BlockPos(1, 1, 1);
        helper.setBlock(hopperPos, Blocks.HOPPER);
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(hopperPos)) instanceof HopperBlockEntity hopper)) {
            throw helper.assertionException("No hopper at %s", hopperPos);
        }

        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        salvager.setItem(0, pickaxe.copy());
        for (int i = 0; i < 5; ++i) {
            HopperBlockEntity.suckInItems(helper.getLevel(), hopper);
        }
        if (!ItemStack.isSameItemSameComponents(salvager.getItem(0), pickaxe)) {
            throw helper.assertionException("A hopper took the pickaxe out of the salvager input slot");
        }

        salvager.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        for (int i = 0; i < 5; ++i) {
            HopperBlockEntity.suckInItems(helper.getLevel(), hopper);
        }
        if (!salvager.getItem(1).isEmpty()) {
            throw helper.assertionException("A hopper did not take items out of the salvager output slot, %s is left", salvager.getItem(1));
        }
        if (!ItemStack.isSameItemSameComponents(salvager.getItem(0), pickaxe)) {
            throw helper.assertionException("A hopper took the pickaxe out of the salvager input slot");
        }
        helper.succeed();
    }

    /**
     * #969: machines restarted their work whenever their contents changed in any way, so a hopper or pipe moving items
     * (or a player topping up an input) kept resetting the progress bar.
     */
    private static void machineProgressSurvivesAutomation(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));

        boolean done = false;
        for (int tick = 0; tick < 2000 && !done; ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
            done = salvager.getItem(0).isEmpty();
            if (tick % 5 == 0) {
                // What hoppers and pipes do after moving items
                salvager.setChanged();
            }
        }
        if (!done) {
            throw helper.assertionException("Salvager never finished while items were being moved in and out of it");
        }
        helper.succeed();
    }

    /**
     * #612, #976: salvaged items must stack with matching items in the output, and the salvager must wait for room
     * instead of destroying results that don't fit.
     */
    private static void salvagerStacksOutputWithoutLoss(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        int outputSlots = salvager.getContainerSize() - 1;

        for (int i = 0; i < 2; ++i) {
            salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));
            runSalvager(helper, salvager, 2000);
            if (!salvager.getItem(0).isEmpty()) {
                throw helper.assertionException("Salvager did not salvage pickaxe %s", i + 1);
            }
        }
        List<ItemStack> outputs = new ArrayList<>();
        for (int slot = 1; slot <= outputSlots; ++slot) {
            if (!salvager.getItem(slot).isEmpty()) {
                outputs.add(salvager.getItem(slot));
            }
        }
        for (int i = 0; i < outputs.size(); ++i) {
            for (int j = i + 1; j < outputs.size(); ++j) {
                ItemStack a = outputs.get(i);
                if (ItemStack.isSameItemSameComponents(a, outputs.get(j)) && a.getCount() < a.getMaxStackSize()) {
                    throw helper.assertionException("Salvaging two pickaxes put %s in separate slots instead of stacking them", a.getItem());
                }
            }
        }
        if (outputs.size() < 2) {
            throw helper.assertionException("Expected a pickaxe to salvage into at least two kinds of items, got %s", outputs);
        }

        // Leave a single free output slot, too few for a pickaxe's results
        for (int slot = 1; slot <= outputSlots; ++slot) {
            salvager.setItem(slot, slot < outputSlots ? new ItemStack(Items.DIRT) : ItemStack.EMPTY);
        }
        salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));
        runSalvager(helper, salvager, 2000);
        if (salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Salvager salvaged a pickaxe without room for its results, destroying some of them");
        }
        for (int slot = 1; slot < outputSlots; ++slot) {
            salvager.setItem(slot, ItemStack.EMPTY);
        }
        runSalvager(helper, salvager, 2000);
        if (!salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Salvager did not continue once its output had room");
        }
        helper.succeed();
    }

    /**
     * Machine outputs must stack. On 26.x machines compared stack sizes when checking whether the output matched, so
     * the alloy forge (and metal press and paint mixer) stopped once two items were in the output slot.
     */
    @SuppressWarnings("unchecked")
    private static void alloyForgeOutputStacks(GameTestHelper helper) {
        AlloyMakerBlockEntity<MetalAlloyRecipe> forge = placeMachine(helper, SgBlocks.ALLOY_FORGE.get(), AlloyMakerBlockEntity.class);
        forge.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        forge.setItem(1, new ItemStack(Items.GOLD_INGOT, 4));

        for (int tick = 0; tick < 4000 && !forge.getItem(0).isEmpty(); ++tick) {
            AlloyMakerBlockEntity.tick(helper.getLevel(), forge.getBlockPos(), forge.getBlockState(), forge);
        }
        ItemStack output = forge.getItem(forge.getOutputSlotIndex());
        if (!forge.getItem(0).isEmpty() || !forge.getItem(1).isEmpty()) {
            throw helper.assertionException("Alloy forge stopped with %s in its output and %s, %s left in its inputs",
                    output, forge.getItem(0), forge.getItem(1));
        }
        if (output.getCount() < 4) {
            throw helper.assertionException("Alloy forge should have made 4 or more alloy items, but made %s", output);
        }
        helper.succeed();
    }

    /**
     * #931: materials with {@code can_salvage} set to false (such as barrier) must not be returned when salvaging a
     * part, while the part's other materials still are.
     */
    private static void unsalvageableMaterialsAreNotReturned(GameTestHelper helper) {
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                .orElseThrow(() -> helper.assertionException("No pickaxe main part item"));
        ItemStack partStack = partItem.create(List.of(
                MaterialInstance.of(Const.Materials.IRON, new ItemStack(Items.IRON_INGOT)),
                MaterialInstance.of(DataResource.material("barrier"), new ItemStack(Items.BARRIER))));
        PartInstance part = PartInstance.from(partStack);
        if (part == null) {
            throw helper.assertionException("Could not create an iron and barrier pickaxe head");
        }

        List<String> results = SalvagingRecipe.salvagePart(part).stream()
                .map(template -> BuiltInRegistries.ITEM.getKey(template.item().value()).toString())
                .toList();
        if (results.contains("minecraft:barrier")) {
            throw helper.assertionException("Salvaging a part gave back barrier, which has can_salvage set to false: %s", results);
        }
        if (!results.contains("minecraft:iron_ingot")) {
            throw helper.assertionException("Salvaging an iron and barrier part should still give back iron: %s", results);
        }
        helper.succeed();
    }

    private static void runSalvager(GameTestHelper helper, SalvagerBlockEntity salvager, int maxTicks) {
        for (int tick = 0; tick < maxTicks && !salvager.getItem(0).isEmpty(); ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
        }
    }

    private static <T extends SgContainerBlockEntity> T placeMachine(GameTestHelper helper, Block block, Class<? super T> type) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        if (!type.isInstance(blockEntity)) {
            throw helper.assertionException("Expected %s at %s, found %s", type.getSimpleName(), pos, blockEntity);
        }
        @SuppressWarnings("unchecked") T result = (T) blockEntity;
        return result;
    }

    private static ItemStack createGear(GameTestHelper helper, GearItem item) {
        return createGear(helper, item, MaterialInstance.of(Const.Materials.IRON));
    }

    /**
     * Builds gear with the given main material, feather fletching, and wood for every other required part, so tests
     * don't depend on random materials.
     */
    private static ItemStack createGear(GameTestHelper helper, GearItem item, MaterialInstance mainMaterial) {
        List<PartInstance> parts = new ArrayList<>();
        for (PartType partType : item.getRequiredParts()) {
            var material = partType == PartTypes.MAIN.get() ? mainMaterial
                    : partType == PartTypes.FLETCHING.get() ? MaterialInstance.of(Const.Materials.FEATHER)
                    : MaterialInstance.of(Const.Materials.WOOD);
            var partItem = partType.getCompoundPartItem(item.getGearType())
                    .orElseThrow(() -> helper.assertionException("No part item for %s", partType));
            PartInstance part = PartInstance.from(partItem.create(material));
            if (part == null) {
                throw helper.assertionException("Could not create %s part from %s", partType, material.getId());
            }
            parts.add(part);
        }

        ItemStack gear = new ItemStack(item);
        GearData.writeConstructionParts(gear, parts);
        GearData.recalculateGearData(gear, null);
        parts.forEach(part -> part.onAddToGear(gear));
        return gear;
    }
}
