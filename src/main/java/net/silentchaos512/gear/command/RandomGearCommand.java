package net.silentchaos512.gear.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.util.GearGenerator;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TextUtil;
import net.silentchaos512.lib.util.NameUtils;
import net.silentchaos512.lib.util.PlayerUtils;

import java.util.Collection;

public final class RandomGearCommand {
    private static final SuggestionProvider<CommandSourceStack> itemIdSuggestions =
            SuggestionProviders.serverOnly((server, context, builder) ->
                    SuggestionContext.suggestResource(BuiltInRegistries.ITEM.stream()
                            .filter(GearHelper::isStandardGear)
                            .map(NameUtils::fromItem), builder)
            );

    private RandomGearCommand() {
    }

    /**
     * Creates the subcommand for use with the unified /sgear command.
     */
    public static ArgumentBuilder<CommandSourceStack, ?> createSubcommand() {
        return Commands.literal("random")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .executes(ctx -> showHelp(ctx.getSource()))
                .then(Commands.literal("help")
                        .executes(ctx -> showHelp(ctx.getSource())))
                .then(buildPlayersArgument());
    }

    private static int showHelp(CommandSourceStack source) {
        source.sendSuccess(() -> TextUtil.translate("command", "help.random.title")
                .withStyle(ChatFormatting.GOLD), false);
        source.sendSuccess(() -> Component.literal("  /sgear random <players> <item> [tier]").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(SGearCommand.HELP_INDENT).withStyle(ChatFormatting.GRAY))
                .append(TextUtil.translate("command", "help.random.give").withStyle(ChatFormatting.GRAY)), false);
        return 1;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sgear_random_gear")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(buildPlayersArgument())
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> buildPlayersArgument() {
        return Commands.argument("players", EntityArgument.players())
                .then(Commands.argument("item", IdentifierArgument.id())
                        .suggests(itemIdSuggestions)
                        .executes(context -> run(
                                context,
                                EntityArgument.getPlayers(context, "players"),
                                IdentifierArgument.getId(context, "item"),
                                3
                        ))
                        .then(Commands.argument("tier", IntegerArgument.integer())
                                .executes(context -> run(
                                        context,
                                        EntityArgument.getPlayers(context, "players"),
                                        IdentifierArgument.getId(context, "item"),
                                        IntegerArgument.getInteger(context, "tier")
                                ))
                        )
                );
    }

    private static int run(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players, Identifier itemId, int tier) throws CommandSyntaxException {
        Item item = BuiltInRegistries.ITEM.get(itemId).orElseThrow().value();
        if (!GearHelper.isStandardGear(item)) {
            context.getSource().sendFailure(Component.translatable("command.silentgear.randomGear.invalidItem"));
            return 0;
        }

        for (ServerPlayer player : players) {
            ItemStack stack = GearGenerator.create((GearItem) item);
            if (!stack.isEmpty()) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.give.success.single", 1, stack.getDisplayName(), player.getDisplayName()), true);
                PlayerUtils.giveItem(player, stack.copy());
            }
        }

        return 1;
    }
}
