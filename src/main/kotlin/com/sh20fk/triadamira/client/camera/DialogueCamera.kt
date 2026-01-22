package com.sh20fk.triadamira.client.camera

import com.sh20fk.triadamira.network.DialogueNpcFreezeNetworking
import com.sh20fk.triadamira.npc.StoryNPC
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.minecraft.client.MinecraftClient
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.util.math.MathHelper
import kotlin.math.atan2
import kotlin.math.sqrt

object DialogueCamera {
    private var isActive = false
    private var targetNPC: StoryNPC? = null
    private var animationProgress = 0f
    private val animationDuration = 20f

    private var originalYaw = 0f
    private var originalPitch = 0f
    private var targetYaw = 0f
    private var targetPitch = 0f

    fun startDialogue(npc: StoryNPC, player: PlayerEntity) {
        if (isActive) return

        isActive = true
        targetNPC = npc
        animationProgress = 0f

        originalYaw = player.yaw
        originalPitch = player.pitch

        val dx = npc.x - player.x
        val dz = npc.z - player.z
        val angleToNPC = Math.toDegrees(atan2(dz, dx)).toFloat() - 90f
        targetYaw = angleToNPC - 15f
        targetPitch = 10f

        // Unlock cursor for UI interaction.
        val client = MinecraftClient.getInstance()
        client.mouse.unlockCursor()

        if (client.player != null) {
            val buf = PacketByteBufs.create()
            buf.writeInt(npc.id)
            ClientPlayNetworking.send(DialogueNpcFreezeNetworking.START_PACKET_ID, buf)
        }

        println("[DialogueCamera] Dialogue started.")
    }

    fun endDialogue() {
        if (!isActive) return

        isActive = false
        val npcId = targetNPC?.id
        targetNPC = null
        animationProgress = 0f

        val client = MinecraftClient.getInstance()
        val player = client.player

        if (player != null) {
            player.setVelocity(0.0, 0.0, 0.0)
            player.input.pressingForward = false
            player.input.pressingBack = false
            player.input.pressingLeft = false
            player.input.pressingRight = false
            player.input.jumping = false
            player.input.sneaking = false
            player.input.movementForward = 0f
            player.input.movementSideways = 0f
            player.setSprinting(false)
        }

        com.sh20fk.triadamira.client.DialogueRenderState.isInDialogue = false
        client.mouse.lockCursor()

        if (client.player != null && npcId != null) {
            val buf = PacketByteBufs.create()
            buf.writeInt(npcId)
            ClientPlayNetworking.send(DialogueNpcFreezeNetworking.END_PACKET_ID, buf)
        }

        println("[DialogueCamera] Cursor locked.")
    }

    fun tick() {
        if (!isActive) return

        val client = MinecraftClient.getInstance()
        val player = client.player ?: return

        if (animationProgress < 1f) {
            animationProgress += 1f / animationDuration
            animationProgress = animationProgress.coerceIn(0f, 1f)
        }

        val t = easeOutCubic(animationProgress)
        player.yaw = lerpAngle(originalYaw, targetYaw, t)
        player.pitch = MathHelper.lerp(t, originalPitch, targetPitch)

        val npc = targetNPC ?: return
        val dx = player.x - npc.x
        val dz = player.z - npc.z
        val dy = (player.eyeY - npc.eyeY).toFloat()
        val dist = sqrt((dx * dx + dz * dz).toFloat().toDouble()).toFloat()
        val yawToPlayer = (Math.toDegrees(atan2(dz, dx)).toFloat() - 90f)
        val pitchToPlayer = (-Math.toDegrees(atan2(dy.toDouble(), dist.toDouble()))).toFloat()

        npc.yaw = yawToPlayer
        npc.bodyYaw = yawToPlayer
        npc.headYaw = yawToPlayer
        npc.pitch = pitchToPlayer
        npc.setVelocity(0.0, 0.0, 0.0)
    }

    fun isInDialogue(): Boolean = isActive

    fun getTargetNpcId(): Int? = targetNPC?.id

    private fun easeOutCubic(t: Float): Float {
        val t2 = 1 - t
        return 1 - (t2 * t2 * t2)
    }

    private fun lerpAngle(start: Float, end: Float, t: Float): Float {
        var delta = ((end - start + 180f) % 360f) - 180f
        if (delta < -180f) delta += 360f
        return start + delta * t
    }
}

