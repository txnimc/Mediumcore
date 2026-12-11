package ol1v3.mediumcore;

import net.minecraft.server.MinecraftServer;
import ol1v3.mediumcore.platform.Platform;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
//?} else {
/*import net.minecraft.world.level.GameRules;
*///?}

/**
 * The mediumcore game rule: whether the world plays by mediumcore rules.
 * <ul>
 * <li>Before 26.1 it is {@code /gamerule mediumcoreMode}, the name the original mod and every earlier version of this
 * port used, so existing worlds keep their value.</li>
 * <li>From 26.1 game rules are registry entries with namespaced ids: {@code /gamerule mediumcore:mediumcore_mode}. A
 * world from an older version still has the old {@code mediumcoreMode} entry in its saved game rules, which the game
 * can no longer read; {@link MediumcoreData} carries that value over once.</li>
 * </ul>
 */
public final class MediumcoreRule {
    /** The name before 26.1, also the key in old worlds' saved game rules. */
    public static final String LEGACY_NAME = "mediumcoreMode";

    //? if >=26.1 {
    public static final String ID = "mediumcore:mediumcore_mode";
    private static GameRule<Boolean> rule;
    //?} else {
    /*private static GameRules.Key<GameRules.BooleanValue> rule;
    *///?}

    private MediumcoreRule() {
    }

    static void register() {
        //? if >=26.1 {
        Platform.get().registerGameRules(() -> rule = GameRules.registerBoolean(ID, GameRuleCategory.PLAYER, false));
        //?} else {
        /*rule = GameRules.register(LEGACY_NAME, GameRules.Category.PLAYER,
            GameRules.BooleanValue.create(false, (server, value) -> MediumcoreHealth.onModeChanged(server, value.get())));
        *///?}
    }

    public static boolean isOn(@Nullable MinecraftServer server) {
        return server != null && isOn(server.getGameRules());
    }

    public static boolean isOn(GameRules rules) {
        if (rule == null)
            return false;
        //? if >=26.1 {
        return rules.get(rule);
        //?} else {
        /*return rules.getBoolean(rule);
        *///?}
    }

    /** Sets the rule. With a server, the change is announced the way /gamerule does (players are updated). */
    public static void set(GameRules rules, boolean on, @Nullable MinecraftServer server) {
        if (rule == null)
            return;
        //? if >=26.1 {
        rules.set(rule, on, server);
        //?} else {
        /*rules.getRule(rule).set(on, server);
        *///?}
    }

    //? if >=26.1 {
    /** Called by the MinecraftServer mixin for every game rule change (26.x has no per-rule callback). */
    public static void onAnyRuleChanged(MinecraftServer server, GameRule<?> changed, Object value) {
        if (rule != null && changed == rule)
            MediumcoreHealth.onModeChanged(server, Boolean.TRUE.equals(value));
    }
    //?}
}
