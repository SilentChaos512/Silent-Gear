package net.silentchaos512.gear.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.gear.trait.Trait;
import net.silentchaos512.gear.gear.trait.effect.AttributeTraitEffect;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearTypes;

import java.util.List;
import java.util.function.Consumer;

/**
 * Smoke tests run by {@code ./gradlew runGameTestServer}. Only registered in dev environments where NeoForge enables
 * game tests, so nothing here is loaded in production.
 */
public final class SgGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SilentGear.MOD_ID);

    private static final String ATTRIBUTE_MODIFIERS_STACK = "attribute_modifiers_from_different_traits_stack";

    static {
        TEST_FUNCTIONS.register(ATTRIBUTE_MODIFIERS_STACK, () -> SgGameTests::attributeModifiersFromDifferentTraitsStack);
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
        registerFunctionTest(event, environment, ATTRIBUTE_MODIFIERS_STACK);
    }

    private static void registerFunctionTest(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment, String name) {
        Identifier id = SilentGear.getId(name);
        event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)
        ));
    }

    /**
     * #876: two different traits adding a modifier to the same attribute must both apply. They used to share a
     * modifier ID, so one replaced the other.
     */
    private static void attributeModifiersFromDifferentTraitsStack(GameTestHelper helper) {
        Trait traitA = SgRegistries.TRAIT.get(SilentGear.getId("mighty"));
        Trait traitB = SgRegistries.TRAIT.get(SilentGear.getId("malleable"));
        if (traitA == null || traitB == null) {
            throw helper.assertionException("Test traits are not loaded (mighty: %s, malleable: %s)", traitA, traitB);
        }

        ItemStack gear = new ItemStack(GearItemSets.SWORD.gearItem());
        AttributeTraitEffect effect = AttributeTraitEffect.builder()
                .addAnySlot(GearTypes.ALL, Attributes.MAX_HEALTH, AttributeModifier.Operation.ADD_VALUE, 2f)
                .build();

        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitA, 1, gear), builder);
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitB, 1, gear), builder);
        // Gear collects trait modifiers more than once; the same trait must not count twice.
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitA, 1, gear), builder);

        // Apply modifiers the way equipment does (add or replace by ID)
        AttributeInstance maxHealth = new AttributeInstance(Attributes.MAX_HEALTH, instance -> {});
        for (ItemAttributeModifiers.Entry entry : builder.build().modifiers()) {
            if (entry.attribute().equals(Attributes.MAX_HEALTH)) {
                maxHealth.removeModifier(entry.modifier().id());
                maxHealth.addTransientModifier(entry.modifier());
            }
        }

        double expected = Attributes.MAX_HEALTH.value().getDefaultValue() + 2 + 2;
        if (Math.abs(maxHealth.getValue() - expected) > 1e-6) {
            throw helper.assertionException(
                    "Expected max health %s (both traits' modifiers applied), but got %s",
                    expected, maxHealth.getValue()
            );
        }
        helper.succeed();
    }
}
