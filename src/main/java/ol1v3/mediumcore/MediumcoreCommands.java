package ol1v3.mediumcore;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * /mediumcore addhearts|removehearts &lt;player&gt; &lt;hearts&gt; and /mediumcore hearts &lt;player&gt; (operators). The
 * amounts are hearts (2 HP each), within the configured limits; they change mediumcore's share of the player's max
 * health only, and only while mediumcore is on.
 */
public final class MediumcoreCommands {
    private MediumcoreCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("mediumcore")
            //? if >=26.4 {
            .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
            //?} else if >=26.1 {
            /*.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            *///?} else {
            /*.requires(source -> source.hasPermission(2))
            *///?}
            .then(literal("addhearts").then(argument("player", EntityArgument.player())
                .then(argument("hearts", IntegerArgument.integer(1, 1000)).executes(context -> change(context, 1)))))
            .then(literal("removehearts").then(argument("player", EntityArgument.player())
                .then(argument("hearts", IntegerArgument.integer(1, 1000)).executes(context -> change(context, -1)))))
            .then(literal("hearts").then(argument("player", EntityArgument.player())
                .executes(MediumcoreCommands::show))));
    }

    private static int change(CommandContext<CommandSourceStack> context, int sign) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        int hearts = IntegerArgument.getInteger(context, "hearts");
        if (!MediumcoreRule.isOn(MediumcoreHealth.server(player))) {
            context.getSource().sendFailure(Component.literal("Mediumcore is off in this world"));
            return 0;
        }
        double changed = MediumcoreHealth.change(player, sign * hearts * 2.0, true);
        double now = MediumcoreHealth.share(player);
        String verb = sign > 0 ? "Gave " : "Took ";
        String preposition = sign > 0 ? " to " : " from ";
        context.getSource().sendSuccess(() -> Component.literal(verb + format(Math.abs(changed) / 2) + " heart(s)" + preposition
            + player.getName().getString() + ": mediumcore max health is now " + format(now / 2) + " hearts"), true);
        return (int) Math.round(Math.abs(changed) / 2);
    }

    private static int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        double share = MediumcoreHealth.share(player);
        if (Double.isNaN(share)) {
            context.getSource().sendFailure(Component.literal("Mediumcore is off in this world"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.literal(player.getName().getString() + " has " + format(share / 2)
            + " mediumcore hearts (" + format(player.getMaxHealth() / 2) + " max hearts in all)"), false);
        return (int) Math.round(share / 2);
    }

    private static String format(double hearts) {
        return hearts == Math.rint(hearts) ? Long.toString((long) hearts) : Double.toString(Math.round(hearts * 10) / 10.0);
    }
}
