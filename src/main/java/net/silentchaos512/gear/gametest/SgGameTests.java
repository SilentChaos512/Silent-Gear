package net.silentchaos512.gear.gametest;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.silentchaos512.gear.crafting.recipe.FillRepairKitRecipe;
import net.silentchaos512.gear.crafting.recipe.GearPartSwapRecipe;
import net.silentchaos512.lib.util.NameUtils;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ForgeHooks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.ICoreItem;
import net.silentchaos512.gear.api.material.IMaterial;
import net.silentchaos512.gear.api.part.IGearPart;
import net.silentchaos512.gear.api.part.IPartData;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.crafting.recipe.salvage.GearSalvagingRecipe;
import net.silentchaos512.gear.gear.material.MaterialManager;
import net.silentchaos512.gear.api.traits.ITrait;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.gear.trait.BlockPlacerTrait;
import net.silentchaos512.gear.gear.trait.EnchantmentTrait;
import net.silentchaos512.gear.gear.trait.TraitSerializers;
import net.silentchaos512.gear.api.material.IMaterialInstance;
import net.silentchaos512.gear.api.material.MaterialList;
import net.silentchaos512.gear.block.salvager.SalvagerTileEntity;
import net.silentchaos512.gear.crafting.recipe.salvage.SalvagingRecipe;
import net.silentchaos512.gear.gear.material.LazyMaterialInstance;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.item.FragmentItem;
import net.silentchaos512.gear.setup.SgBlocks;
import net.silentchaos512.gear.gear.part.PartData;
import net.silentchaos512.gear.item.CraftingItems;
import net.silentchaos512.gear.gear.part.PartManager;
import net.silentchaos512.gear.gear.trait.TraitManager;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TraitHelper;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Smoke and regression tests, run with {@code ./gradlew runGameTestServer}. The build fails if a required test fails.
 */
@GameTestHolder(SilentGear.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SgGameTests {
    private static final String EMPTY = "empty";

    private SgGameTests() {}

    /**
     * Silent Gear's materials, parts and traits all load from its data.
     */
    @GameTest(template = EMPTY)
    public static void dataLoads(GameTestHelper helper) {
        if (MaterialManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No materials loaded");
        }
        if (PartManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No parts loaded");
        }
        if (TraitManager.getValues().isEmpty()) {
            throw new GameTestAssertException("No traits loaded");
        }
        helper.succeed();
    }

    /**
     * Gear must stop in its broken state (one durability left) instead of being destroyed, when the config does not
     * allow it to break permanently. Damage of more than one point at a time (sickles cutting many plants, heavy hits
     * on armor, shields blocking) used to go past it and destroy the item (#962, #964, #666).
     */
    @GameTest(template = EMPTY)
    public static void gearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockSurvivalPlayer();
        for (ICoreItem item : List.of(SgItems.SICKLE.get(), SgItems.HELMET.get(), SgItems.SHIELD.get())) {
            // One heavy hit from above the broken state
            checkBreaksWithoutBeingDestroyed(player, item, failures, false, 3, 10);
            checkBreaksWithoutBeingDestroyed(player, item, failures, true, 3, 10);
            // Single points of damage, continuing after it is broken
            checkBreaksWithoutBeingDestroyed(player, item, failures, false, 2, 1, 1, 1);
            checkBreaksWithoutBeingDestroyed(player, item, failures, true, 2, 1, 1, 1);
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Gear repaired from a broken state by other mods (anvils, mending) must be recalculated, or it keeps its broken
     * state data, such as having no traits.
     */
    @GameTest(template = EMPTY)
    public static void gearIsRecalculatedWhenRepairedFromBroken(GameTestHelper helper) {
        ItemStack pickaxe = createGear(SgItems.PICKAXE.get());
        if (TraitHelper.getCachedTraits(pickaxe).isEmpty()) {
            throw new GameTestAssertException("An iron pickaxe should have traits");
        }
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - 1);
        if (!GearHelper.isBroken(pickaxe) || !TraitHelper.getCachedTraits(pickaxe).isEmpty()) {
            throw new GameTestAssertException("A broken pickaxe should have no traits");
        }
        pickaxe.setDamageValue(0);
        if (TraitHelper.getCachedTraits(pickaxe).isEmpty()) {
            throw new GameTestAssertException("A repaired pickaxe should have its traits back");
        }
        helper.succeed();
    }

    /**
     * #966: gear with a red card breaks like a vanilla item, even when the config does not let gear break permanently.
     */
    @GameTest(template = EMPTY)
    public static void redCardGearBreaksPermanently(GameTestHelper helper) {
        ItemStack pickaxe = createGearWithRedCard(SgItems.PICKAXE.get());
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - 2);
        pickaxe.hurtAndBreak(10, helper.makeMockSurvivalPlayer(), p -> {});
        if (!pickaxe.isEmpty()) {
            throw new GameTestAssertException("A red card pickaxe should be destroyed when it runs out of durability, but has damage "
                    + pickaxe.getDamageValue() + " of " + pickaxe.getMaxDamage());
        }
        helper.succeed();
    }

    /**
     * #966: salvaging gear uses up its red card instead of giving it back.
     */
    @GameTest(template = EMPTY)
    public static void salvagingUsesUpTheRedCard(GameTestHelper helper) {
        ItemStack pickaxe = createGearWithRedCard(SgItems.PICKAXE.get());
        List<ItemStack> results = new GearSalvagingRecipe(SilentGear.getId("test_salvaging")).getPossibleResults(new SimpleContainer(pickaxe));
        if (results.isEmpty()) {
            throw new GameTestAssertException("Salvaging a pickaxe should give something back");
        }
        if (results.stream().anyMatch(stack -> stack.is(CraftingItems.RED_CARD_UPGRADE.asItem()))) {
            throw new GameTestAssertException("Salvaging should not give back the red card, but got " + results);
        }
        helper.succeed();
    }

    private static ItemStack createGearWithRedCard(ICoreItem item) {
        List<IPartData> parts = new ArrayList<>(GearData.getConstructionParts(createGear(item)));
        PartData redCard = PartData.from(new ItemStack(CraftingItems.RED_CARD_UPGRADE));
        if (redCard == null) {
            throw new GameTestAssertException("The red card is not a part");
        }
        parts.add(redCard);
        ItemStack gear = item.construct(parts);
        if (!TraitHelper.hasTrait(gear, Const.Traits.RED_CARD)) {
            throw new GameTestAssertException("Gear with a red card should have the red card trait");
        }
        return gear;
    }

    /**
     * #612: salvaged items must stack with matching items in the output, and the salvager must not need every output
     * slot to be empty. It must still wait for room instead of destroying results that don't fit.
     */
    @GameTest(template = EMPTY)
    public static void salvagerStacksOutputWithoutLoss(GameTestHelper helper) {
        SalvagerTileEntity salvager = placeSalvager(helper);
        int outputSlots = salvager.getContainerSize() - 1;

        for (int i = 0; i < 2; ++i) {
            salvager.setItem(0, createGear(SgItems.PICKAXE.get()));
            runSalvager(helper, salvager, 2000);
            if (!salvager.getItem(0).isEmpty()) {
                throw new GameTestAssertException("Salvager did not salvage pickaxe " + (i + 1) + " with output " + outputsOf(salvager));
            }
        }
        List<ItemStack> outputs = outputsOf(salvager);
        for (int i = 0; i < outputs.size(); ++i) {
            for (int j = i + 1; j < outputs.size(); ++j) {
                ItemStack a = outputs.get(i);
                if (ItemStack.isSameItemSameTags(a, outputs.get(j)) && a.getCount() < a.getMaxStackSize()) {
                    throw new GameTestAssertException("Salvaging two pickaxes put " + a.getItem() + " in separate slots instead of stacking them");
                }
            }
        }
        if (outputs.size() < 2) {
            throw new GameTestAssertException("Expected a pickaxe to salvage into at least two kinds of items, got " + outputs);
        }

        // Leave a single free output slot, too few for a pickaxe's results
        for (int slot = 1; slot <= outputSlots; ++slot) {
            salvager.setItem(slot, slot < outputSlots ? new ItemStack(Items.DIRT) : ItemStack.EMPTY);
        }
        salvager.setItem(0, createGear(SgItems.PICKAXE.get()));
        runSalvager(helper, salvager, 2000);
        if (salvager.getItem(0).isEmpty()) {
            throw new GameTestAssertException("Salvager salvaged a pickaxe without room for its results, destroying some of them");
        }
        for (int slot = 1; slot < outputSlots; ++slot) {
            salvager.setItem(slot, ItemStack.EMPTY);
        }
        runSalvager(helper, salvager, 2000);
        if (!salvager.getItem(0).isEmpty()) {
            throw new GameTestAssertException("Salvager did not continue once its output had room");
        }
        helper.succeed();
    }

    private static SalvagerTileEntity placeSalvager(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, SgBlocks.SALVAGER.get());
        if (!(helper.getBlockEntity(pos) instanceof SalvagerTileEntity salvager)) {
            throw new GameTestAssertException("No salvager block entity");
        }
        return salvager;
    }

    private static void runSalvager(GameTestHelper helper, SalvagerTileEntity salvager, int maxTicks) {
        for (int tick = 0; tick < maxTicks && !salvager.getItem(0).isEmpty(); ++tick) {
            SalvagerTileEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
        }
    }

    private static List<ItemStack> outputsOf(SalvagerTileEntity salvager) {
        List<ItemStack> outputs = new ArrayList<>();
        for (int slot = 1; slot < salvager.getContainerSize(); ++slot) {
            if (!salvager.getItem(slot).isEmpty()) {
                outputs.add(salvager.getItem(slot));
            }
        }
        return outputs;
    }

    /**
     * #931: materials with can_salvage set to false are not given back when salvaging parts. Compound materials (like
     * alloys) still are, since their data allows it.
     */
    @GameTest(template = EMPTY)
    public static void salvagingSkipsUnsalvageableMaterials(GameTestHelper helper) {
        ItemStack ironAndBarrier = SgItems.PICKAXE_HEAD.get().create(List.of(
                LazyMaterialInstance.of(Const.Materials.IRON), LazyMaterialInstance.of(SilentGear.getId("barrier"))));
        List<ItemStack> results = salvagePart(ironAndBarrier);
        if (results.stream().anyMatch(stack -> stack.is(Items.BARRIER) || barrierFragment(stack))) {
            throw new GameTestAssertException("Barrier can't be salvaged, but salvaging gave " + results);
        }
        if (results.isEmpty()) {
            throw new GameTestAssertException("The iron in the part should still be salvaged");
        }

        ItemStack alloy = SgItems.ALLOY_INGOT.get().create(MaterialList.of(
                LazyMaterialInstance.of(Const.Materials.IRON), LazyMaterialInstance.of(Const.Materials.DIAMOND)));
        MaterialInstance alloyMaterial = MaterialInstance.from(alloy);
        if (alloyMaterial == null) {
            throw new GameTestAssertException("The alloy ingot is not a material");
        }
        List<ItemStack> alloyResults = salvagePart(SgItems.PICKAXE_HEAD.get().create(alloyMaterial));
        if (alloyResults.isEmpty()) {
            throw new GameTestAssertException("Salvaging an alloy pickaxe head should give the alloy back");
        }
        helper.succeed();
    }

    private static boolean barrierFragment(ItemStack stack) {
        if (!stack.is(SgItems.FRAGMENT.get())) return false;
        IMaterialInstance material = FragmentItem.getMaterial(stack);
        return material != null && material.getId().equals(SilentGear.getId("barrier"));
    }

    private static List<ItemStack> salvagePart(ItemStack partItem) {
        PartData part = PartData.from(partItem);
        if (part == null) {
            throw new GameTestAssertException("Not a part: " + partItem);
        }
        return SalvagingRecipe.salvage(part);
    }

    /**
     * #650, #875: a hammer must break the 3x3 area around the block being mined, on the face the player mined it from.
     * It used to center the area on whatever block the player's eyes were looking at, so blocks broken by other mods
     * (like Excavation, which recursed until the game crashed) or by players in VR (where you mine with your hand, not
     * your eyes) broke the wrong blocks.
     */
    @GameTest(template = EMPTY)
    public static void hammerBreaksAroundTheMinedBlock(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Not added to the player list, but able to receive packets
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-mock-player"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        player.setGameMode(GameType.SURVIVAL);
        ItemStack hammer = createGear(SgItems.HAMMER.get(), Const.Materials.DIAMOND);
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);

        // Two 3x3 stone walls facing north, high above the test area and away from other tests' blocks. The player looks at the center of wall A.
        BlockPos base = helper.absolutePos(new BlockPos(1, 2, 1)).above(100);
        BlockPos centerA = base.offset(1, 1, 4);
        BlockPos centerB = base.offset(7, 1, 4);
        player.moveTo(centerA.getX() + 0.5, centerA.getY() + 0.5 - player.getEyeHeight(), base.getZ() + 0.5, 0f, 0f);

        List<String> failures = new ArrayList<>();
        try {
            // Mined normally: the area around the block being looked at
            buildWalls(level, centerA, centerB);
            ForgeHooks.onLeftClickBlock(player, centerA, Direction.NORTH, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
            player.gameMode.destroyBlock(centerA);
            checkWall(level, centerA, 0, "wall A after mining its center", failures);
            checkWall(level, centerB, 9, "wall B after mining the center of wall A", failures);

            // Broken by another mod, without the player mining it: only that block
            buildWalls(level, centerA, centerB);
            player.gameMode.destroyBlock(centerB);
            checkWall(level, centerA, 9, "wall A after another mod broke the center of wall B", failures);
            checkWall(level, centerB, 8, "wall B after another mod broke its center", failures);

            // Mined while looking somewhere else (VR): the area around the block being mined
            buildWalls(level, centerA, centerB);
            ForgeHooks.onLeftClickBlock(player, centerB, Direction.NORTH, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
            player.gameMode.destroyBlock(centerB);
            checkWall(level, centerA, 9, "wall A after mining the center of wall B", failures);
            checkWall(level, centerB, 0, "wall B after mining its center", failures);
        } finally {
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-1, -1, 0), base.offset(10, 4, 6))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException("Hammer broke the wrong blocks: " + String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void buildWalls(ServerLevel level, BlockPos... centers) {
        for (BlockPos center : centers) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0))) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void checkWall(ServerLevel level, BlockPos center, int expectedStone, String what, List<String> failures) {
        int stone = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0))) {
            if (level.getBlockState(pos).is(Blocks.STONE)) {
                ++stone;
            }
        }
        if (stone != expectedStone) {
            failures.add(what + " has " + stone + " stone, expected " + expectedStone);
        }
    }

    /**
     * #923: when two traits add the same enchantment, the higher level must win, whichever trait is applied first.
     * Enchantments the player added are never changed.
     */
    @GameTest(template = EMPTY)
    public static void traitEnchantmentsKeepTheHighestLevel(GameTestHelper helper) {
        ITrait fireAspectI = enchantmentTrait("test_fire_aspect_1", 1);
        ITrait fireAspectII = enchantmentTrait("test_fire_aspect_2", 2);
        List<String> failures = new ArrayList<>();

        for (List<ITrait> order : List.of(List.of(fireAspectI, fireAspectII), List.of(fireAspectII, fireAspectI))) {
            ItemStack sword = createGear(SgItems.SWORD.get());
            EnchantmentHelper.setEnchantments(Map.of(), sword);
            order.forEach(trait -> trait.onRecalculatePost(new TraitActionContext(null, 1, sword)));
            int level = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, sword);
            if (level != 2) {
                failures.add("Fire Aspect I and II traits applied in the order " + order.stream().map(t -> t.getId().getPath()).toList() + " gave level " + level);
            }
        }

        ItemStack enchanted = createGear(SgItems.SWORD.get());
        EnchantmentHelper.setEnchantments(Map.of(Enchantments.FIRE_ASPECT, 1), enchanted);
        fireAspectII.onRecalculatePost(new TraitActionContext(null, 1, enchanted));
        EnchantmentTrait.removeTraitEnchantments(enchanted);
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, enchanted) != 1) {
            failures.add("A trait replaced the player's own Fire Aspect I, which was then lost when trait enchantments were removed");
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static ITrait enchantmentTrait(String name, int fireAspectLevel) {
        String json = "{\"type\": \"silentgear:enchantment\", \"max_level\": 1,"
                + " \"name\": {\"text\": \"" + name + "\"}, \"description\": {\"text\": \"\"},"
                + " \"enchantments\": {\"melee_weapon\": [{\"enchantment\": \"minecraft:fire_aspect\", \"level\": [" + fireAspectLevel + "]}]}}";
        return TraitSerializers.deserialize(SilentGear.getId(name), GsonHelper.parse(json));
    }

    /**
     * #844: Ignite places fire. Fire has no item, so placing it by using a fake block item did nothing.
     */
    @GameTest(template = EMPTY)
    public static void ignitePlacesFire(GameTestHelper helper) {
        if (!(TraitManager.get(Const.Traits.IGNITE.getId()) instanceof BlockPlacerTrait ignite)) {
            throw new GameTestAssertException("Ignite should be a block placer trait");
        }
        BlockPos stone = new BlockPos(1, 2, 1);
        helper.setBlock(stone, Blocks.STONE);
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack pickaxe = createGear(SgItems.PICKAXE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        BlockPos absolute = helper.absolutePos(stone);
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
        ignite.onItemUse(context, 1);
        if (!helper.getBlockState(stone.above()).is(Blocks.FIRE)) {
            throw new GameTestAssertException("Ignite should place fire on top of the stone, but placed " + helper.getBlockState(stone.above()));
        }
        helper.setBlock(stone.above(), Blocks.AIR);
        helper.succeed();
    }

    /**
     * #724: colors are found once per layer and frame, not once per quad, and changes to an item show on the next frame.
     */
    @GameTest(template = EMPTY)
    public static void gearColorsAreFoundOncePerLayer(GameTestHelper helper) {
        ItemStack stack = new ItemStack(Items.STICK);
        ItemStack other = new ItemStack(Items.STICK);
        int[] calls = new int[1];
        var cache = new net.silentchaos512.gear.client.util.LayerColorCache((s, layer) -> {
            ++calls[0];
            return s.getCount() * 10 + layer;
        });
        List<Integer> colors = new ArrayList<>();
        for (int layer = 0; layer < 2; ++layer) {
            for (int quad = 0; quad < 50; ++quad) {
                colors.add(cache.getColor(stack, layer));
            }
        }
        if (calls[0] != 2 || colors.get(49) != 10 || colors.get(99) != 11) {
            throw new GameTestAssertException("Expected 2 lookups for 2 layers, but got " + calls[0] + " with colors " + colors);
        }
        other.setCount(2);
        if (cache.getColor(other, 1) != 21) {
            throw new GameTestAssertException("A different item got the last item's color");
        }
        cache.getColor(stack, 1);
        stack.setCount(3);
        net.silentchaos512.gear.client.util.LayerColorCache.nextFrame();
        if (cache.getColor(stack, 1) != 31) {
            throw new GameTestAssertException("The color did not change after the item did");
        }
        helper.succeed();
    }

    /**
     * #598: a prospector hammer scans away from the clicked face in every direction, including up and down. Traits that
     * work on the top and bottom of blocks, like Refractive, still do.
     */
    @GameTest(template = EMPTY)
    public static void prospectorHammerWorksInEveryDirection(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockSurvivalPlayer();
        ItemStack hammer = createGear(SgItems.PROSPECTOR_HAMMER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        var hammerItem = (net.silentchaos512.gear.item.gear.GearProspectorHammerItem) hammer.getItem();
        // Near the top of the world, where there is only air. The test server's world has real terrain, and the tests run
        // at a random spot, so natural ores could be in the scanned area anywhere lower.
        BlockPos center = helper.absolutePos(new BlockPos(1, 2, 1)).atY(level.getMaxBuildHeight() - 20);
        List<String> failures = new ArrayList<>();
        for (Direction face : Direction.values()) {
            Direction scan = face.getOpposite();
            // The other two axes
            Direction side1 = Direction.fromAxisAndDirection(scan.getAxis() == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X, Direction.AxisDirection.POSITIVE);
            Direction side2 = Direction.fromAxisAndDirection(scan.getAxis() == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z, Direction.AxisDirection.POSITIVE);
            // Ores in two corners of the 3x3 area, and others just outside of it: too far to the side, too deep, and behind
            Map<BlockPos, Block> blocks = Map.of(
                    center, Blocks.STONE,
                    center.relative(scan, 4).relative(side1).relative(side2), Blocks.IRON_ORE,
                    center.relative(scan, 2).relative(side1, -1).relative(side2, -1), Blocks.GOLD_ORE,
                    center.relative(scan, 2).relative(side1, 2), Blocks.COAL_ORE,
                    center.relative(scan, 2).relative(side2, 2), Blocks.LAPIS_ORE,
                    center.relative(scan, 5), Blocks.DIAMOND_ORE,
                    center.relative(face, 1), Blocks.EMERALD_ORE);
            blocks.forEach((pos, block) -> level.setBlockAndUpdate(pos, block.defaultBlockState()));

            var hit = new BlockHitResult(Vec3.atCenterOf(center), face, center, false);
            var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            var found = hammerItem.getTargetedBlocks(context, 5, face).stream().map(state -> state.getBlock()).collect(java.util.stream.Collectors.toSet());
            if (!found.equals(java.util.Set.of(Blocks.IRON_ORE, Blocks.GOLD_ORE))) {
                failures.add("scanning " + scan + " found " + found);
            }
            var result = hammer.useOn(context);
            // Clicks that do nothing return PASS
            if (result != net.minecraft.world.InteractionResult.SUCCESS) {
                failures.add("using the hammer on the " + face + " face returned " + result);
            }
            // Other tests use this spot too
            blocks.keySet().forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        }

        ItemStack refractiveHammer = createGear(SgItems.PROSPECTOR_HAMMER.get(), DataResource.material("lumium"));
        player.setItemInHand(InteractionHand.MAIN_HAND, refractiveHammer);
        level.setBlockAndUpdate(center, Blocks.STONE.defaultBlockState());
        refractiveHammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(center).add(0, 0.5, 0), Direction.UP, center, false)));
        if (!level.getBlockState(center.above()).is(SgBlocks.PHANTOM_LIGHT.get())) {
            failures.add("a hammer with Refractive placed " + level.getBlockState(center.above()) + " instead of a phantom light");
        }
        level.setBlockAndUpdate(center.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(center, Blocks.AIR.defaultBlockState());

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #1019: a broken prospector hammer must not prospect (or take more damage).
     */
    @GameTest(template = EMPTY)
    public static void brokenProspectorHammerDoesNothing(GameTestHelper helper) {
        BlockPos stone = new BlockPos(1, 2, 1);
        helper.setBlock(stone, Blocks.STONE);
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack hammer = createGear(SgItems.PROSPECTOR_HAMMER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        BlockPos absolute = helper.absolutePos(stone);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute).add(0.5, 0, 0), Direction.EAST, absolute, false);

        var working = hammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (working != net.minecraft.world.InteractionResult.SUCCESS) {
            throw new GameTestAssertException("Prospector hammer should prospect when not broken, but returned " + working);
        }

        hammer.setDamageValue(hammer.getMaxDamage());
        if (!GearHelper.isBroken(hammer)) {
            throw new GameTestAssertException("Prospector hammer should be broken at damage "
                    + hammer.getDamageValue() + " / " + hammer.getMaxDamage());
        }
        var broken = hammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (broken != net.minecraft.world.InteractionResult.PASS) {
            throw new GameTestAssertException("Broken prospector hammer should do nothing, but returned " + broken);
        }
        helper.succeed();
    }

    /**
     * #1018: Road Maker must not turn grass into a path under a solid block, which vanilla never allows.
     */
    @GameTest(template = EMPTY)
    public static void roadMakerSkipsCoveredGrass(GameTestHelper helper) {
        if (!(TraitManager.get(Const.Traits.ROAD_MAKER.getId()) instanceof net.silentchaos512.gear.gear.trait.BlockFillerTrait roadMaker)) {
            throw new GameTestAssertException("Road Maker should be a block filler trait");
        }
        BlockPos open = new BlockPos(1, 2, 1);
        BlockPos covered = open.east();
        helper.setBlock(open, Blocks.GRASS_BLOCK);
        helper.setBlock(open.above(), Blocks.AIR);
        helper.setBlock(covered, Blocks.GRASS_BLOCK);
        helper.setBlock(covered.above(), Blocks.STONE);
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, createGear(SgItems.EXCAVATOR.get()));
        BlockPos absolute = helper.absolutePos(open);
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
        var result = roadMaker.onItemUse(context, 1);

        if (!helper.getBlockState(open).is(Blocks.DIRT_PATH)) {
            throw new GameTestAssertException("Road Maker should make a path on open grass (result " + result
                    + ", found " + helper.getBlockState(open) + ")");
        }
        if (!helper.getBlockState(covered).is(Blocks.GRASS_BLOCK)) {
            throw new GameTestAssertException("Road Maker should leave grass under stone alone, but found "
                    + helper.getBlockState(covered));
        }
        helper.setBlock(covered.above(), Blocks.AIR);
        helper.succeed();
    }

    /**
     * #938: a dispenser with Silent Gear shears shears a sheep in front of it, like vanilla shears, instead of
     * spitting the shears out.
     */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void dispenserUsesSilentGearShears(GameTestHelper helper) {
        BlockPos dispenserPos = new BlockPos(1, 2, 1);
        helper.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        if (!(helper.getBlockEntity(dispenserPos) instanceof DispenserBlockEntity dispenser)) {
            throw new GameTestAssertException("No dispenser block entity");
        }
        dispenser.setItem(0, createGear(SgItems.SHEARS.get()));
        Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, dispenserPos.east());
        helper.setBlock(dispenserPos.west(), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            if (!sheep.isSheared()) {
                throw new GameTestAssertException("The sheep was not sheared");
            }
            if (!dispenser.getItem(0).is(SgItems.SHEARS.get())) {
                throw new GameTestAssertException("The shears should stay in the dispenser");
            }
        });
    }

    /**
     * Traits that add damage (brittle) must not take gear past its broken state either. Damage was limited before
     * traits added to it, so the extra point destroyed the item (#962, #964, #666).
     */
    @GameTest(template = EMPTY)
    public static void brittleGearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockSurvivalPlayer();
        for (ICoreItem item : List.of(SgItems.SICKLE.get(), SgItems.HELMET.get(), SgItems.SHIELD.get())) {
            ItemStack gear = createGear(item);
            // Brittle at level 10 always activates (10% per level), adding one damage
            setTraits(gear, "silentgear:brittle", 10);
            int maxDamage = gear.getMaxDamage();
            gear.setDamageValue(maxDamage - 2);
            gear.hurtAndBreak(1, player, p -> {});
            String name = String.valueOf(ForgeRegistries.ITEMS.getKey(item.asItem()));
            if (gear.isEmpty()) {
                failures.add(name + " was destroyed by brittle");
            } else if (gear.getDamageValue() != maxDamage - 1) {
                failures.add(String.format("%s should be broken, but has damage %d of %d", name, gear.getDamageValue(), maxDamage));
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #876: two different traits adding a modifier to the same attribute must both apply. They used to share a
     * modifier UUID (made from the attribute and slot only), so one replaced the other.
     */
    @GameTest(template = EMPTY)
    public static void attributeModifiersFromDifferentTraitsStack(GameTestHelper helper) {
        ItemStack chestplate = createGear(SgItems.CHESTPLATE.get());
        // Heavy I: -1% movement speed, light III: +3% movement speed
        setTraits(chestplate, "silentgear:heavy", 1, "silentgear:light", 3);

        AttributeInstance speed = new AttributeInstance(Attributes.MOVEMENT_SPEED, instance -> {});
        speed.setBaseValue(0.1);
        // Applied the way LivingEntity applies equipment modifiers
        chestplate.getAttributeModifiers(EquipmentSlot.CHEST).get(Attributes.MOVEMENT_SPEED).forEach(mod -> {
            speed.removeModifier(mod.getId());
            speed.addTransientModifier(mod);
        });
        double expected = 0.1 * (1 - 0.01 + 0.03);
        if (Math.abs(speed.getValue() - expected) > 1e-6) {
            throw new GameTestAssertException("Movement speed should be " + expected
                    + " (both traits' modifiers applied), but got " + speed.getValue());
        }
        helper.succeed();
    }

    /**
     * One data file that fails to load must be skipped and reported, not fail the whole reload, which stops the world
     * from loading (#978). The trait is the mistake from #978 (an attribute modifier with no attribute); the material
     * and part files are malformed JSON.
     */
    @GameTest(template = EMPTY)
    public static void invalidDataFilesAreSkipped(GameTestHelper helper) {
        ResourceManager base = helper.getLevel().getServer().getResourceManager();
        List<String> failures = new ArrayList<>();
        try {
            checkInvalidFileIsSkipped(failures, "trait", base, "silentgear_traits",
                    "{\"type\": \"silentgear:attribute\", \"attribute_modifiers\": {\"all\": [{\"value\": 1}]}}",
                    TraitManager.INSTANCE::onResourceManagerReload,
                    id -> TraitManager.get(id) != null, Const.Traits.MALLEABLE.getId(),
                    () -> TraitManager.getErrorMessages(null));
            checkInvalidFileIsSkipped(failures, "material", base, "silentgear_materials", "{\"type\": ",
                    MaterialManager.INSTANCE::onResourceManagerReload,
                    id -> MaterialManager.get(id) != null, Const.Materials.IRON.getId(),
                    () -> MaterialManager.getErrorMessages(null));
            checkInvalidFileIsSkipped(failures, "part", base, "silentgear_parts", "{\"type\": ",
                    PartManager.INSTANCE::onResourceManagerReload,
                    id -> PartManager.get(id) != null, SilentGear.getId("binding"),
                    () -> PartManager.getErrorMessages(null));
        } finally {
            // Put the real data back for the other tests
            TraitManager.INSTANCE.onResourceManagerReload(base);
            MaterialManager.INSTANCE.onResourceManagerReload(base);
            PartManager.INSTANCE.onResourceManagerReload(base);
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void checkInvalidFileIsSkipped(List<String> failures, String typeName, ResourceManager base, String dataPath, String json,
                                                  Consumer<ResourceManager> reload, Predicate<ResourceLocation> isLoaded, ResourceLocation validId,
                                                  Supplier<Collection<Component>> errorMessages) {
        ResourceLocation invalidId = SilentGear.getId("invalid_" + typeName + "_for_testing");
        ResourceLocation file = new ResourceLocation(invalidId.getNamespace(), dataPath + "/" + invalidId.getPath() + ".json");
        try {
            reload.accept(withExtraResource(base, file, json));
        } catch (Exception ex) {
            failures.add("One invalid " + typeName + " failed the whole reload: " + ex);
            return;
        }
        if (isLoaded.test(invalidId)) {
            failures.add("The invalid " + typeName + " should not have loaded");
        }
        if (!isLoaded.test(validId)) {
            failures.add("Valid " + typeName + "s should still load, but " + validId + " is missing");
        }
        if (errorMessages.get().isEmpty()) {
            failures.add("The invalid " + typeName + " should be reported to players");
        }
    }

    /**
     * #682: materials and parts are found from an item through a lookup instead of testing every one. The result must be
     * the same as testing each in load order, for every item and for every item a material or part lists, including
     * the custom alloy items that differ only by NBT.
     */
    @GameTest(template = EMPTY)
    public static void itemLookupMatchesTestingEachInOrder(GameTestHelper helper) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS) {
            stacks.add(new ItemStack(item));
        }
        for (IMaterial material : MaterialManager.getValues()) {
            Collections.addAll(stacks, material.getIngredient().getItems());
        }
        for (IGearPart part : PartManager.getValues()) {
            Collections.addAll(stacks, part.getIngredient().getItems());
        }

        List<String> failures = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;

            IMaterial expectedMaterial = null;
            for (IMaterial material : MaterialManager.getValues()) {
                if (material.getIngredient().test(stack)) {
                    expectedMaterial = material;
                    break;
                }
            }
            IMaterial material = MaterialManager.from(stack);
            if (material != expectedMaterial && failures.size() < 10) {
                failures.add(stack + " " + stack.getTag() + ": material " + material + ", expected " + expectedMaterial);
            }

            IGearPart expectedPart = null;
            for (IGearPart part : PartManager.getValues()) {
                if (part.getIngredient().test(stack)) {
                    expectedPart = part;
                    break;
                }
            }
            IGearPart part = PartManager.from(stack);
            if (part != expectedPart && failures.size() < 10) {
                failures.add(stack + " " + stack.getTag() + ": part " + part + ", expected " + expectedPart);
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        if (MaterialManager.from(new ItemStack(Items.IRON_INGOT)) == null) {
            throw new GameTestAssertException("Iron ingots should be a material");
        }
        helper.succeed();
    }

    /**
     * #682: the item lookup is cached, so it must be rebuilt when materials are reloaded.
     */
    @GameTest(template = EMPTY)
    public static void itemLookupSeesReloadedMaterials(GameTestHelper helper) {
        ResourceManager base = helper.getLevel().getServer().getResourceManager();
        ResourceLocation id = SilentGear.getId("bedrock_material_for_testing");
        ResourceLocation file = new ResourceLocation(id.getNamespace(), "silentgear_materials/" + id.getPath() + ".json");
        String json = "{\"type\": \"silentgear:standard\", \"harvest_tier\": \"minecraft:wood\", \"name\": {\"text\": \"Test\"},"
                + " \"crafting_items\": {\"main\": {\"item\": \"minecraft:bedrock\"}}}";
        ItemStack bedrock = new ItemStack(Items.BEDROCK);
        int count = MaterialManager.getValues().size();
        try {
            if (MaterialManager.from(bedrock) != null) {
                throw new GameTestAssertException("Bedrock should not be a material before the reload");
            }
            MaterialManager.INSTANCE.onResourceManagerReload(withExtraResource(base, file, json));
            IMaterial material = MaterialManager.from(bedrock);
            if (material == null || !material.getId().equals(id)) {
                throw new GameTestAssertException("Bedrock should be " + id + " after the reload, got " + material);
            }
            if (MaterialManager.getValues().size() != count + 1) {
                throw new GameTestAssertException("Expected " + (count + 1) + " materials, got " + MaterialManager.getValues().size());
            }
        } finally {
            MaterialManager.INSTANCE.onResourceManagerReload(base);
        }
        if (MaterialManager.from(bedrock) != null) {
            throw new GameTestAssertException("Bedrock should not be a material after reloading the real data");
        }
        helper.succeed();
    }

    /**
     * Reloading data while another thread iterates over it must not throw a ConcurrentModificationException (#926).
     * The reload happens on the same thread here, between two steps of the iteration, so the test is deterministic.
     */
    @GameTest(template = EMPTY)
    public static void dataCanBeIteratedDuringReload(GameTestHelper helper) {
        ResourceManager resourceManager = helper.getLevel().getServer().getResourceManager();
        List<String> failures = new ArrayList<>();
        checkIteratesDuringReload(failures, "traits", TraitManager.getValues(), () -> TraitManager.INSTANCE.onResourceManagerReload(resourceManager));
        checkIteratesDuringReload(failures, "trait keys", TraitManager.getKeys(), () -> TraitManager.INSTANCE.onResourceManagerReload(resourceManager));
        checkIteratesDuringReload(failures, "parts", PartManager.getValues(), () -> PartManager.INSTANCE.onResourceManagerReload(resourceManager));
        checkIteratesDuringReload(failures, "materials", MaterialManager.getValues(), () -> MaterialManager.INSTANCE.onResourceManagerReload(resourceManager));
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void checkIteratesDuringReload(List<String> failures, String name, Collection<?> values, Runnable reload) {
        Iterator<?> iterator = values.iterator();
        if (!iterator.hasNext()) {
            failures.add("No " + name + " loaded");
            return;
        }
        iterator.next();
        reload.run();
        try {
            while (iterator.hasNext()) {
                iterator.next();
            }
        } catch (ConcurrentModificationException ex) {
            failures.add("Iterating " + name + " during a reload threw " + ex);
        }
    }

    /**
     * Wraps a resource manager so that it also lists one extra JSON file, as if a datapack added it.
     */
    private static ResourceManager withExtraResource(ResourceManager base, ResourceLocation id, String content) {
        PackResources source = base.listPacks().findFirst().orElseThrow();
        Resource extra = new Resource(source, () -> new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
        return new ResourceManager() {
            @Override
            public Set<String> getNamespaces() {
                return base.getNamespaces();
            }

            @Override
            public List<Resource> getResourceStack(ResourceLocation location) {
                return location.equals(id) ? List.of(extra) : base.getResourceStack(location);
            }

            @Override
            public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
                Map<ResourceLocation, Resource> map = new LinkedHashMap<>(base.listResources(path, filter));
                if (id.getPath().startsWith(path + "/") && filter.test(id)) {
                    map.put(id, extra);
                }
                return map;
            }

            @Override
            public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
                return base.listResourceStacks(path, filter);
            }

            @Override
            public Stream<PackResources> listPacks() {
                return base.listPacks();
            }

            @Override
            public Optional<Resource> getResource(ResourceLocation location) {
                return location.equals(id) ? Optional.of(extra) : base.getResource(location);
            }
        };
    }

    /**
     * Replaces the gear's traits. Takes pairs of trait ID and level.
     */
    static void setTraits(ItemStack gear, Object... traitsAndLevels) {
        ListTag traits = new ListTag();
        for (int i = 0; i < traitsAndLevels.length; i += 2) {
            CompoundTag trait = new CompoundTag();
            trait.putString("Name", (String) traitsAndLevels[i]);
            trait.putByte("Level", ((Integer) traitsAndLevels[i + 1]).byteValue());
            traits.add(trait);
        }
        gear.getOrCreateTagElement("SGear_Data").getCompound("Properties").put("Traits", traits);
    }

    private static void checkBreaksWithoutBeingDestroyed(Player player, ICoreItem item, List<String> failures, boolean silentGearDamage, int durabilityLeft, int... hits) {
        ItemStack gear = createGear(item);
        // Remove traits, since some (malleable, brittle, ...) change damage amounts at random
        setTraits(gear);
        int maxDamage = gear.getMaxDamage();
        gear.setDamageValue(maxDamage - durabilityLeft);
        for (int amount : hits) {
            if (silentGearDamage) {
                GearHelper.attemptDamage(gear, amount, player, EquipmentSlot.MAINHAND);
            } else {
                gear.hurtAndBreak(amount, player, p -> {});
            }
        }
        String name = ForgeRegistries.ITEMS.getKey(item.asItem()) + (silentGearDamage ? " (attemptDamage)" : " (hurtAndBreak)");
        if (gear.isEmpty()) {
            failures.add(String.format("%s was destroyed by %s damage with %d durability left", name, Arrays.toString(hits), durabilityLeft));
        } else if (gear.getDamageValue() != maxDamage - 1 || !GearHelper.isBroken(gear)) {
            failures.add(String.format("%s should be broken after %s damage, but has damage %d of %d",
                    name, Arrays.toString(hits), gear.getDamageValue(), maxDamage));
        }
    }

    /**
     * Builds gear with an iron main part, feather fletching, and wood for every other required part, so tests
     * don't depend on random materials.
     */
    /**
     * #953: some mods call a recipe's assemble without checking matches first. Filling a repair kit must not crash
     * when the grid has materials but no kit.
     */
    @GameTest(template = EMPTY)
    public static void fillingARepairKitWithoutAKitDoesNotCrash(GameTestHelper helper) {
        FillRepairKitRecipe recipe = new FillRepairKitRecipe(SilentGear.getId("fill_repair_kit"), CraftingBookCategory.MISC);
        CraftingContainer grid = craftingGrid(new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND));
        ItemStack result = recipe.assemble(grid, helper.getLevel().registryAccess());
        if (!result.isEmpty()) {
            throw new GameTestAssertException("Expected no result without a repair kit, got " + result);
        }
        helper.succeed();
    }

    /**
     * #669, #639: arrows, fishing rods and elytra must accept a new rod, cord and binding when swapping parts. Elytra
     * must not accept a coating, which they blacklist, and part types with an alias must be listed once.
     */
    @GameTest(template = EMPTY)
    public static void partSwapAcceptsEveryRequiredPartType(GameTestHelper helper) {
        GearPartSwapRecipe recipe = new GearPartSwapRecipe(SilentGear.getId("swap_gear_part"), CraftingBookCategory.MISC);
        assertPartSwap(helper, recipe, SgItems.ARROW.get(), PartType.ROD, Const.Materials.WOOD, true);
        assertPartSwap(helper, recipe, SgItems.FISHING_ROD.get(), PartType.CORD, Const.Materials.STRING, true);
        assertPartSwap(helper, recipe, SgItems.ELYTRA.get(), PartType.BINDING, Const.Materials.STRING, true);
        assertPartSwap(helper, recipe, SgItems.ELYTRA.get(), PartType.COATING, Const.Materials.DIAMOND, false);

        List<PartType> partTypes = new ArrayList<>(PartType.getValues());
        if (partTypes.size() != new HashSet<>(partTypes).size()) {
            throw new GameTestAssertException("Part types are listed more than once: " + partTypes.stream().map(PartType::getName).toList());
        }
        helper.succeed();
    }

    private static void assertPartSwap(GameTestHelper helper, GearPartSwapRecipe recipe, ICoreItem item, PartType partType, DataResource<IMaterial> material, boolean expected) {
        ItemStack gear = createGear(item, item == SgItems.ELYTRA.get() ? Const.Materials.FEATHER : Const.Materials.IRON);
        ItemStack partItem = partType.makeCompoundPart(item.getGearType(), material)
                .orElseThrow(() -> new GameTestAssertException("No part item for " + partType.getName()))
                .getItem();
        boolean matches = recipe.matches(craftingGrid(gear, partItem), helper.getLevel());
        if (matches != expected) {
            throw new GameTestAssertException("Swapping a " + partType.getName() + " onto " + NameUtils.fromItem(item.asItem())
                    + (expected ? " should" : " should not") + " be allowed");
        }
    }

    /**
     * #643: vanilla gear converted to Silent Gear gear must have as many materials as crafting it with blueprints.
     */
    @GameTest(template = EMPTY)
    public static void convertedVanillaGearHasFullMaterialCounts(GameTestHelper helper) {
        assertConvertedMaterialCounts(helper, Items.IRON_PICKAXE, "iron_pickaxe", 3, 2);
        assertConvertedMaterialCounts(helper, Items.IRON_SWORD, "iron_sword", 2, 2);
        assertConvertedMaterialCounts(helper, Items.DIAMOND_CHESTPLATE, "diamond_chestplate", 8, 0);
        helper.succeed();
    }

    private static void assertConvertedMaterialCounts(GameTestHelper helper, Item vanillaItem, String recipeName, int mainCount, int rodCount) {
        Recipe<?> recipe = helper.getLevel().getRecipeManager().byKey(SilentGear.getId("gear/convert/" + recipeName))
                .orElseThrow(() -> new GameTestAssertException("No conversion recipe for " + recipeName));
        ItemStack gear = ((CraftingRecipe) recipe).assemble(craftingGrid(new ItemStack(vanillaItem)), helper.getLevel().registryAccess());
        assertMaterialCount(gear, PartType.MAIN, mainCount, recipeName);
        if (rodCount > 0) {
            assertMaterialCount(gear, PartType.ROD, rodCount, recipeName);
        }
    }

    private static void assertMaterialCount(ItemStack gear, PartType partType, int expected, String name) {
        List<PartData> parts = GearData.getConstructionParts(gear).getPartsOfType(partType);
        if (parts.size() != 1) {
            throw new GameTestAssertException("Converted " + name + " should have one " + partType.getName() + " part, has " + parts.size());
        }
        int count = parts.get(0).getMaterials().size();
        if (count != expected) {
            throw new GameTestAssertException("Converted " + name + " " + partType.getName() + " should have " + expected + " materials, has " + count);
        }
    }

    /**
     * #724: gear that does not store its material items, like converted vanilla gear, looks up a default item each time
     * its name is needed, which is every tick for a held item. That was slow for large tags like planks, so the item must
     * only be looked up again after ingredients change.
     */
    @GameTest(template = EMPTY)
    public static void defaultMaterialItemsAreCached(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        int[] lookups = {0};
        Item[] item = {Items.OAK_PLANKS};
        IMaterial material = (IMaterial) java.lang.reflect.Proxy.newProxyInstance(IMaterial.class.getClassLoader(), new Class<?>[]{IMaterial.class}, (proxy, method, args) ->
                switch (method.getName()) {
                    case "getIngredient" -> {
                        ++lookups[0];
                        yield net.minecraft.world.item.crafting.Ingredient.of(item[0]);
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        // Changing a returned stack must not affect later ones
        MaterialManager.getDefaultItem(material).setCount(5);
        ItemStack second = MaterialManager.getDefaultItem(material);
        if (!second.is(Items.OAK_PLANKS) || second.getCount() != 1) {
            failures.add("second lookup returned " + second);
        }
        if (lookups[0] != 1) {
            failures.add("the ingredient was used " + lookups[0] + " times for 2 lookups");
        }
        item[0] = Items.BIRCH_PLANKS;
        MaterialManager.onIngredientsChanged();
        ItemStack changed = MaterialManager.getDefaultItem(material);
        if (!changed.is(Items.BIRCH_PLANKS)) {
            failures.add("lookup after the ingredient changed returned " + changed);
        }

        // Real converted gear still finds an item for each material
        Recipe<?> recipe = helper.getLevel().getRecipeManager().byKey(SilentGear.getId("gear/convert/iron_pickaxe")).orElseThrow();
        ItemStack gear = ((CraftingRecipe) recipe).assemble(craftingGrid(new ItemStack(Items.IRON_PICKAXE)), helper.getLevel().registryAccess());
        for (PartData part : GearData.getConstructionParts(gear)) {
            for (IMaterialInstance mat : part.getMaterials()) {
                if (!mat.get().getIngredient().test(mat.getItem())) {
                    failures.add(mat.getId() + " in a converted pickaxe has the item " + mat.getItem());
                }
            }
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #615: netherwood saplings must grow into trees on their soil.
     */
    @GameTest(template = EMPTY)
    public static void netherwoodSaplingGrows(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // The test server's world has real terrain, and the tests run at a random spot, so a fixed height above the
        // test can be inside a hill. Grow the tree near the top of the world, where there is only air.
        BlockPos testPos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos soil = new BlockPos(testPos.getX(), level.getMaxBuildHeight() - 20, testPos.getZ());
        BlockPos saplingPos = soil.above();
        level.setBlockAndUpdate(soil, Blocks.NETHERRACK.defaultBlockState());
        level.setBlockAndUpdate(saplingPos, SgBlocks.NETHERWOOD_SAPLING.get().defaultBlockState());
        try {
            for (int i = 0; i < 2 && level.getBlockState(saplingPos).is(SgBlocks.NETHERWOOD_SAPLING.get()); ++i) {
                SgBlocks.NETHERWOOD_SAPLING.get().advanceTree(level, saplingPos, level.getBlockState(saplingPos), level.getRandom());
            }
            if (!level.getBlockState(saplingPos).is(SgBlocks.NETHERWOOD_LOG.get())) {
                // Report anything in the space the tree needs, so a failure says what blocked it
                List<String> blocking = new ArrayList<>();
                for (BlockPos pos : BlockPos.betweenClosed(saplingPos.offset(-2, 1, -2), saplingPos.offset(2, 10, 2))) {
                    if (!level.getBlockState(pos).isAir() && blocking.size() < 10) {
                        blocking.add(level.getBlockState(pos) + " at " + pos.subtract(saplingPos).toShortString());
                    }
                }
                throw new GameTestAssertException("Netherwood sapling did not grow, found " + level.getBlockState(saplingPos)
                        + " at y=" + saplingPos.getY() + (blocking.isEmpty() ? ", nothing in the way" : ", in the way: " + String.join(", ", blocking)));
            }
        } finally {
            for (BlockPos pos : BlockPos.betweenClosed(soil.offset(-4, 0, -4), soil.offset(4, 12, 4))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        helper.succeed();
    }

    private static CraftingContainer craftingGrid(ItemStack... stacks) {
        AbstractContainerMenu menu = new AbstractContainerMenu(null, -1) {
            @Override
            public ItemStack quickMoveStack(Player player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return true;
            }
        };
        CraftingContainer grid = new TransientCraftingContainer(menu, 3, 3);
        for (int i = 0; i < stacks.length; ++i) {
            grid.setItem(i, stacks[i]);
        }
        return grid;
    }

    static ItemStack createGear(ICoreItem item) {
        return createGear(item, Const.Materials.IRON);
    }

    private static ItemStack createGear(ICoreItem item, DataResource<IMaterial> mainMaterial) {
        List<IPartData> parts = new ArrayList<>();
        for (PartType partType : item.getRequiredParts()) {
            var material = partType == PartType.MAIN ? mainMaterial
                    : partType == PartType.FLETCHING ? Const.Materials.FEATHER
                    : Const.Materials.WOOD;
            parts.add(partType.makeCompoundPart(item.getGearType(), material)
                    .orElseThrow(() -> new GameTestAssertException("No part item for " + partType.getName())));
        }
        return item.construct(parts);
    }

    /**
     * #651: a full blueprint book used in a crafting table must keep all of its blueprints, however often it is cycled
     * and crafted with.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookSurvivesCyclingAndCrafting(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-mock-player"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        player.setGameMode(GameType.SURVIVAL);
        var item = SgItems.BLUEPRINT_BOOK.get();
        ItemStack book = item.createdFullyLoadedBook();
        int expected = countBlueprints(book);
        var menu = new net.minecraft.world.inventory.CraftingMenu(1, player.getInventory(),
                net.minecraft.world.inventory.ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        player.containerMenu = menu;
        menu.getSlot(1).set(book);

        int crafts = 0;
        for (int i = 0; i < 3 * expected; ++i) {
            menu.getSlot(2).set(new ItemStack(Items.OAK_PLANKS, 8));
            menu.getSlot(3).set(new ItemStack(Items.OAK_PLANKS, 8));
            // What the server does when the cycle key is pressed
            item.onCycleKeyPress(menu.getSlot(1).getItem(), net.silentchaos512.gear.network.KeyPressOnItemPacket.Type.CYCLE_NEXT);
            menu.slotsChanged(menu.getSlot(1).container);
            menu.broadcastChanges();
            if (menu.getSlot(0).hasItem()) {
                menu.clicked(0, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, player);
                player.getInventory().clearContent();
                ++crafts;
            }
            int count = countBlueprints(menu.getSlot(1).getItem());
            if (count != expected) {
                throw new GameTestAssertException(String.format("Book has %d of %d blueprints after cycling %d times and crafting %d times", count, expected, i + 1, crafts));
            }
        }
        if (crafts == 0) {
            throw new GameTestAssertException("Nothing was crafted with the blueprint book");
        }
        helper.succeed();
    }

    /**
     * #651: blueprints put into the book must be stored in it right away, not when its screen closes. The player is
     * saved before that when they quit or the server stops. Blueprints added to a stack in the book must not vanish.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookStoresBlueprintsRightAway(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack book = new ItemStack(SgItems.BLUEPRINT_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        var menu = new net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainer(1, player.getInventory(), book);
        int firstPlayerSlot = SgItems.BLUEPRINT_BOOK.get().getInventorySize(book);

        // Shift-click one stack in, then another that joins it
        int expected = 0;
        for (int size : new int[]{2, 1}) {
            player.getInventory().setItem(9, new ItemStack(SgItems.ROD_BLUEPRINT.get(), size));
            menu.quickMoveStack(player, firstPlayerSlot);
            expected += size;
            int count = countBlueprints(player.getMainHandItem());
            if (count != expected) {
                failures.add(String.format("Book has %d blueprints after shift-clicking %d in", count, expected));
            }
        }
        // Take one out with the mouse
        menu.clicked(0, 1, net.minecraft.world.inventory.ClickType.PICKUP, player);
        int left = expected - menu.getCarried().getCount();
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after taking some out, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        menu.removed(player);
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after closing it, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Pressing the offhand swap key in the blueprint book's screen used to crash. It must move the blueprint, and never
     * put a book into a book.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookAllowsOffhandSwap(GameTestHelper helper) {
        Player player = helper.makeMockSurvivalPlayer();
        ItemStack book = new ItemStack(SgItems.BLUEPRINT_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        player.getInventory().setItem(9, new ItemStack(SgItems.ROD_BLUEPRINT.get()));
        var menu = new net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainer(1, player.getInventory(), book);
        menu.quickMoveStack(player, SgItems.BLUEPRINT_BOOK.get().getInventorySize(book));

        menu.clicked(0, 40, net.minecraft.world.inventory.ClickType.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.ROD_BLUEPRINT.get()) || countBlueprints(book) != 0) {
            throw new GameTestAssertException("Blueprint was not moved to the offhand, which has " + player.getOffhandItem());
        }

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(SgItems.BLUEPRINT_BOOK.get()));
        menu.clicked(0, 40, net.minecraft.world.inventory.ClickType.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.BLUEPRINT_BOOK.get())) {
            throw new GameTestAssertException("A blueprint book was moved into a blueprint book");
        }
        helper.succeed();
    }

    /**
     * Looking at a blueprint book must not change it. Storage mods compare the NBT of the items they hold, so they lose
     * track of an item that changes when it is read.
     */
    @GameTest(template = EMPTY)
    public static void readingBlueprintBookDoesNotChangeIt(GameTestHelper helper) {
        var item = SgItems.BLUEPRINT_BOOK.get();
        for (ItemStack book : List.of(new ItemStack(item), item.createdFullyLoadedBook())) {
            // As saved by 3.6.9 and older
            if (book.getTagElement("Inventory") != null) {
                book.getOrCreateTagElement("Inventory").putInt("Size", 27);
            }
            ItemStack before = book.copy();
            int count = countBlueprints(book);
            item.getGearType(book);
            item.getPartType(book);
            if (!ItemStack.matches(before, book)) {
                throw new GameTestAssertException("Reading the book changed its NBT from " + before.getTag() + " to " + book.getTag());
            }
            if (count != countBlueprints(before)) {
                throw new GameTestAssertException("Copy of the book has different contents");
            }
        }
        helper.succeed();
    }

    /**
     * Like the smithing table, the anvil must not take an upgrade that the gear can't use or already has. It used to
     * charge levels and take the upgrade for nothing.
     */
    @GameTest(template = EMPTY)
    public static void anvilRefusesUpgradesThatDoNotFit(GameTestHelper helper) {
        ItemStack sword = createGear(SgItems.SWORD.get());
        ItemStack hammer = createGear(SgItems.HAMMER.get());
        ItemStack upgrade = new ItemStack(CraftingItems.RED_CARD_UPGRADE);
        ItemStack widePlate = new ItemStack(CraftingItems.WIDE_PLATE_UPGRADE);
        List<String> failures = new ArrayList<>();

        ItemStack upgraded = getAnvilResult(helper, sword, upgrade);
        if (GearData.getPartOfType(upgraded, PartType.MISC_UPGRADE) == null) {
            failures.add("did not put a red card on a sword");
        }
        if (GearData.getPartOfType(getAnvilResult(helper, hammer, widePlate), PartType.MISC_UPGRADE) == null) {
            failures.add("did not put a wide plate upgrade on a hammer");
        }
        if (!getAnvilResult(helper, upgraded, upgrade).isEmpty()) {
            failures.add("took a red card for a sword that has one");
        }
        if (!getAnvilResult(helper, sword, widePlate).isEmpty()) {
            failures.add("took a wide plate upgrade for a sword");
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException("The anvil " + String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Gear can have any number of different misc upgrades, so adding another one in an anvil must keep the old ones.
     */
    @GameTest(template = EMPTY)
    public static void anvilKeepsExistingUpgrades(GameTestHelper helper) {
        ItemStack gear = createGear(SgItems.HAMMER.get());
        int partCount = GearData.getConstructionParts(gear).size();
        var upgrades = List.of(CraftingItems.RED_CARD_UPGRADE, CraftingItems.WIDE_PLATE_UPGRADE);
        for (var upgrade : upgrades) {
            gear = getAnvilResult(helper, gear, new ItemStack(upgrade));
        }

        var parts = GearData.getConstructionParts(gear);
        long upgradeCount = parts.stream().filter(part -> part.getType() == PartType.MISC_UPGRADE).count();
        if (upgradeCount != upgrades.size() || parts.size() != partCount + upgrades.size()) {
            throw new GameTestAssertException(String.format("Hammer should have %d upgrades and %d parts in total, but has %d and %d",
                    upgrades.size(), partCount + upgrades.size(), upgradeCount, parts.size()));
        }
        helper.succeed();
    }

    private static ItemStack getAnvilResult(GameTestHelper helper, ItemStack left, ItemStack right) {
        Player player = helper.makeMockSurvivalPlayer();
        AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(left.copy());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(right.copy());
        menu.createResult();
        return menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
    }

    private static int countBlueprints(ItemStack book) {
        var inventory = SgItems.BLUEPRINT_BOOK.get().getInventory(book);
        int count = 0;
        for (int i = 0; i < inventory.getSlots(); ++i) {
            count += inventory.getStackInSlot(i).getCount();
        }
        return count;
    }
}
