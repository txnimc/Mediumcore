package ol1v3.mediumcore.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import ol1v3.mediumcore.MediumcoreCommands;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds /mediumcore whenever the game builds its command tree: the same on every loader, no Fabric API. */
@Mixin(Commands.class)
public class CommandsMixin {
    //? if >=26.4 {
    // 26.4: the tree is filled by a static method and the Commands object no longer keeps the dispatcher
    @Inject(method = "registerVanillaCommands", at = @At("RETURN"))
    private static void mediumcore$register(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
        MediumcoreCommands.register(dispatcher);
    }
    //?} else {
    /*@Shadow @Final private CommandDispatcher<CommandSourceStack> dispatcher;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mediumcore$register(Commands.CommandSelection selection, CommandBuildContext context, CallbackInfo ci) {
        MediumcoreCommands.register(this.dispatcher);
    }
    *///?}
}
