package com.sh20fk.triadamira.mixin;

import com.sh20fk.triadamira.client.DialogueRenderState;
import net.minecraft.client.Keyboard;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void blockAllKeys(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
                closeDialogueHudRenderer();
                ci.cancel();
                return;
            }
            ci.cancel();
        }
    }

    private void closeDialogueHudRenderer() {
        try {
            Class<?> rendererClass = Class.forName("com.sh20fk.triadamira.client.hud.DialogueHudRenderer");
            Object instance = rendererClass.getField("INSTANCE").get(null);
            rendererClass.getMethod("close").invoke(instance);
        } catch (Exception ignored) {
        }
    }
}
