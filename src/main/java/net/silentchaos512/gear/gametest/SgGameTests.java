package net.silentchaos512.gear.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.gear.material.MaterialManager;
import net.silentchaos512.gear.gear.part.PartManager;
import net.silentchaos512.gear.gear.trait.TraitManager;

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
}
