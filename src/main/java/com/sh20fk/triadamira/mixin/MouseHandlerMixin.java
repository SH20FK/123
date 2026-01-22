package com.sh20fk.triadamira.mixin;

import com.sh20fk.triadamira.client.DialogueRenderState;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseHandlerMixin {

    @Inject(method = "lockCursor", at = @At("HEAD"), cancellable = true)
    private void preventLockCursor(CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            ci.cancel();
        }
    }
}
