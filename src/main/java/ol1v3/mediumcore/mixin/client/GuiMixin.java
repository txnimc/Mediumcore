package ol1v3.mediumcore.mixin.client;

// 1.20.1 draws hearts from one icon sheet, without sprites: HeartTypeMixin does this on later versions.
//? if <1.20.2 {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import ol1v3.mediumcore.Mediumcore;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Unique private static final ResourceLocation MEDIUMCORE_FULL = new ResourceLocation(Mediumcore.MOD_ID, "textures/gui/sprites/hud/heart/full.png");
    @Unique private static final ResourceLocation MEDIUMCORE_FULL_BLINKING = new ResourceLocation(Mediumcore.MOD_ID, "textures/gui/sprites/hud/heart/full_blinking.png");
    @Unique private static final ResourceLocation MEDIUMCORE_HALF = new ResourceLocation(Mediumcore.MOD_ID, "textures/gui/sprites/hud/heart/half.png");
    @Unique private static final ResourceLocation MEDIUMCORE_HALF_BLINKING = new ResourceLocation(Mediumcore.MOD_ID, "textures/gui/sprites/hud/heart/half_blinking.png");

    // v is the row in the icon sheet: 0 for normal hearts, another row for hardcore ones
    @Inject(method = "renderHeart", at = @At("HEAD"), cancellable = true)
    private void mediumcore$heart(GuiGraphics graphics, Gui.HeartType type, int x, int y, int v, boolean blinking, boolean half, CallbackInfo ci) {
        if (type != Gui.HeartType.NORMAL || v != 0 || !MediumcoreClientState.active || !Mediumcore.CONFIG.mediumcoreHeartTexture.get())
            return;
        ResourceLocation sprite = half ? (blinking ? MEDIUMCORE_HALF_BLINKING : MEDIUMCORE_HALF) : (blinking ? MEDIUMCORE_FULL_BLINKING : MEDIUMCORE_FULL);
        graphics.blit(sprite, x, y, 0, 0, 9, 9, 9, 9);
        ci.cancel();
    }
}
*///?}
