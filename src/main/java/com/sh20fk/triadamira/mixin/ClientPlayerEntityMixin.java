package com.sh20fk.triadamira.mixin;

import com.sh20fk.triadamira.client.DialogueRenderState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void freezeMovement(CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;

            // Total freeze.
            player.setVelocity(Vec3d.ZERO);
            player.velocityModified = true;
            player.input.pressingForward = false;
            player.input.pressingBack = false;
            player.input.pressingLeft = false;
            player.input.pressingRight = false;
            player.input.jumping = false;
            player.input.sneaking = false;
            player.input.movementForward = 0;
            player.input.movementSideways = 0;
            player.setSprinting(false);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void freezeTick(CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;
            player.setVelocity(Vec3d.ZERO);
            player.velocityModified = true;
        }
    }

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void blockMove(MovementType type, Vec3d movement, CallbackInfo ci) {
        if (DialogueRenderState.INSTANCE.shouldHideHUD()) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void resetInputAfterDialogue(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;
        if (!DialogueRenderState.INSTANCE.shouldHideHUD()
            && (player.input.movementForward != 0 || player.input.movementSideways != 0)) {
            player.input.movementForward = 0;
            player.input.movementSideways = 0;
            player.input.pressingForward = false;
            player.input.pressingBack = false;
            player.input.pressingLeft = false;
            player.input.pressingRight = false;
        }
    }
}
