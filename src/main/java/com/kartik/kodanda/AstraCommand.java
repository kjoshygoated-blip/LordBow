package com.kartik.kodanda;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

/** /astra list   and   /astra <name or number> */
public class AstraCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("astra")
                .then(Commands.literal("list").executes(c -> list(c.getSource())))
                .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                Arrays.stream(ArrowKind.values()).map(ArrowKind::id), b))
                        .executes(c -> select(c.getSource(), StringArgumentType.getString(c, "name")))));
    }

    private static int select(CommandSourceStack src, String name) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ArrowKind k = ArrowKind.byId(name);
        if (k == null) {
            try {
                int n = Integer.parseInt(name);
                if (n >= 1 && n <= ArrowKind.values().length) k = ArrowKind.values()[n - 1];
            } catch (NumberFormatException ignored) {
            }
        }
        if (k == null) {
            src.sendFailure(Component.literal("Unknown astra. Use /astra list"));
            return 0;
        }
        if (!KodandaBowItem.select(p, k)) {
            src.sendFailure(Component.literal("Hold the Kodanda bow first"));
            return 0;
        }
        return 1;
    }

    private static int list(CommandSourceStack src) {
        ArrowKind[] all = ArrowKind.values();
        for (int i = 0; i < all.length; i += 10) {
            StringBuilder sb = new StringBuilder();
            sb.append(i + 1).append("-").append(Math.min(i + 10, all.length)).append(": ");
            for (int j = i; j < Math.min(i + 10, all.length); j++) {
                if (j > i) sb.append(", ");
                sb.append(all[j].id());
            }
            final String line = sb.toString();
            src.sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }
}
