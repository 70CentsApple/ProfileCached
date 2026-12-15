package one.tranic.pfc.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import one.tranic.pfc.config.Config;

@SuppressWarnings("unused")
public class ProfileCachedCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            register(dispatcher);
        });
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var rootCommand = Commands.literal("pfc")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS));

        rootCommand.then(Commands.literal("reload")
                .executes((ctx) -> reload(ctx.getSource()))
        );

        rootCommand.then(Commands.literal("cleanall")
                .executes(ProfileCachedCommand::clean)
        );

        rootCommand.then(Commands.literal("clean")
                .then(Commands.argument("player", StringArgument.word())
                        .suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> {
                            for (String playerName : server.getPlayerNames())
                                builder.suggest(playerName);
                            return builder.buildFuture();
                        }))
                        .executes((ctx) -> cleanPlayer(ctx, StringArgument.getString(ctx, "player"))))
        );
        rootCommand.then(Commands.literal("size").executes(ProfileCachedCommand::size));

        dispatcher.register(rootCommand);
    }

    private static int reload(CommandSourceStack source) {
        Config.reload();

        source.sendSuccess(() -> Component.literal("Profile Cached is reloaded!"), true);
        return 1;
    }

    private static int clean(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var cache = Config.getCachedMain().cache();
        if (cache == null) {
            source.sendFailure(Component.literal("Profile Cached is not enabled!"));
            return 0;
        }
        cache.invalidateAll();
        source.sendSuccess(() -> Component.literal("All caches have been cleaned!"), true);
        return 1;
    }

    private static int cleanPlayer(CommandContext<CommandSourceStack> ctx, String player) {
        var source = ctx.getSource();
        var cache = Config.getCachedMain().cache();
        if (cache == null) {
            source.sendFailure(Component.literal("Profile Cached is not enabled!"));
            return 0;
        }
        if (!cache.invalidate(player)) {
            source.sendFailure(Component.literal("Player " + player + " is not cached!"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Cache for player " + player + " has been cleaned!"), true);
        return 1;
    }

    private static int size(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var cache = Config.getCachedMain().cache();
        if (cache == null) {
            source.sendFailure(Component.literal("Profile Cached is not enabled!"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Profile Cached Size: " + cache.size()), true);
        return 1;
    }
}
