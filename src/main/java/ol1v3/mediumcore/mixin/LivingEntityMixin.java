package ol1v3.mediumcore.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ol1v3.mediumcore.MediumcoreHealth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eating or drinking an item tagged mediumcore:restores_max_health. Hooked where the game finishes using any item
 * (right before ItemStack.finishUsingItem), so modded foods count too, also when their Item class overrides
 * finishUsingItem.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow protected ItemStack useItem;

    @Inject(method = "completeUsingItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private void mediumcore$finishUsing(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player)
            MediumcoreHealth.onFinishUsing(player, this.useItem);
    }
}
