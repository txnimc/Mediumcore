package ol1v3.mediumcore.mixin.client;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ol1v3.mediumcore.MediumcoreHealth;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "❤ Restores Max Health" on items that do, while the world plays mediumcore. */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void mediumcore$tooltip(CallbackInfoReturnable<List<Component>> cir) {
        if (!MediumcoreClientState.active || !((ItemStack) (Object) this).is(MediumcoreHealth.RESTORES_MAX_HEALTH))
            return;
        List<Component> lines = cir.getReturnValue();
        // an empty list is a hidden tooltip
        if (lines == null || lines.isEmpty())
            return;
        try {
            lines.add(Component.translatableWithFallback("tooltip.mediumcore.restores_max_health", "❤ Restores Max Health").withStyle(ChatFormatting.RED));
        } catch (UnsupportedOperationException ignored) {
            // another mod returned a list that cannot be changed
        }
    }
}
