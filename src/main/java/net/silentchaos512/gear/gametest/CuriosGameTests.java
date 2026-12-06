package net.silentchaos512.gear.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.ICoreItem;
import net.silentchaos512.gear.setup.SgItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.List;
import java.util.UUID;

/**
 * Tests for Curios compatibility, kept apart from {@link SgGameTests} so that class does not depend on Curios. They
 * pass without running if Curios is not installed.
 */
@GameTestHolder(SilentGear.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CuriosGameTests {
    private static final String EMPTY = "empty";

    private CuriosGameTests() {}

    /**
     * #786, #676: two identical curios in different slots must both add their attributes. Silent Gear ignored the
     * slot UUID Curios passes in, so both used the same modifier UUIDs and only one counted. Removing one then removed
     * the bonus of the other too.
     */
    @GameTest(template = EMPTY)
    public static void identicalCuriosStackTheirAttributes(GameTestHelper helper) {
        if (!ModList.get().isLoaded("curios")) {
            helper.succeed();
            return;
        }
        ItemStack bracelet = SgGameTests.createGear(SgItems.BRACELET.get());
        SgGameTests.setTraits(bracelet, "silentgear:bastion", 1);
        ICurio curio = getCurio(bracelet);
        Player player = helper.makeMockSurvivalPlayer();
        AttributeInstance armor = new AttributeInstance(Attributes.ARMOR, instance -> {});

        // Applied the way Curios applies them: each slot passes its own UUID
        for (int index = 0; index < 2; ++index) {
            SlotContext slot = new SlotContext("bracelet", player, index, false, true);
            UUID slotUuid = UUID.nameUUIDFromBytes(("bracelet" + index).getBytes());
            for (AttributeModifier modifier : curio.getAttributeModifiers(slot, slotUuid).get(Attributes.ARMOR)) {
                armor.removeModifier(modifier.getId());
                armor.addTransientModifier(modifier);
            }
        }

        // Bastion I adds 1 armor per bracelet
        if (Math.abs(armor.getValue() - 2.0) > 1e-6) {
            throw new GameTestAssertException("Two Bastion I bracelets should give 2 armor, but gave " + armor.getValue());
        }
        helper.succeed();
    }

    /**
     * #1015: Silent Gear curios must follow Curios' normal drop rules (drop on death, or go to a corpse mod) instead
     * of always staying on the player.
     */
    @GameTest(template = EMPTY)
    public static void curiosUseTheDefaultDropRule(GameTestHelper helper) {
        if (!ModList.get().isLoaded("curios")) {
            helper.succeed();
            return;
        }
        Player player = helper.makeMockSurvivalPlayer();
        for (ICoreItem item : List.of(SgItems.BRACELET.get(), SgItems.RING.get())) {
            ICurio curio = getCurio(SgGameTests.createGear(item));
            ICurio.DropRule rule = curio.getDropRule(new SlotContext("ring", player, 0, false, true),
                    helper.getLevel().damageSources().generic(), 0, true);
            if (rule != ICurio.DropRule.DEFAULT) {
                throw new GameTestAssertException(item + " should use the default drop rule, but uses " + rule);
            }
        }
        helper.succeed();
    }

    private static ICurio getCurio(ItemStack stack) {
        return CuriosApi.getCuriosHelper().getCurio(stack)
                .orElseThrow(() -> new GameTestAssertException(stack + " should be a curio"));
    }
}
