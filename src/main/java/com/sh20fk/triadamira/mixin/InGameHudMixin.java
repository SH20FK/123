package com.sh20fk.triadamira.mixin;

import com.sh20fk.triadamira.client.DialogueRenderState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void triada_hideCrosshair(DrawContext context, CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideCrosshair()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void triada_hideHotbar(float tickDelta, DrawContext context, CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            ci.cancel();
        }
    }
}
