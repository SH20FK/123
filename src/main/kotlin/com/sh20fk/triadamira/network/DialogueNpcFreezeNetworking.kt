package com.sh20fk.triadamira.network

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.entity.mob.MobEntity
import net.minecraft.util.Identifier
import net.minecraft.util.math.MathHelper
import kotlin.math.sqrt

object DialogueNpcFreezeNetworking {
    val START_PACKET_ID: Identifier = Identifier("triadamira", "dialogue_start")
    val END_PACKET_ID: Identifier = Identifier("triadamira", "dialogue_end")

    fun registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(START_PACKET_ID) { server, player, _, buf, _ ->
            val entityId = buf.readInt()
            server.execute {
                val entity = player.world.getEntityById(entityId)
                if (entity is MobEntity) {
                    entity.setAiDisabled(true)
                    entity.navigation.stop()
                    entity.setVelocity(0.0, 0.0, 0.0)
                    val dx = player.x - entity.x
                    val dz = player.z - entity.z
                    val dy = player.eyeY - entity.eyeY
                    val yaw = (MathHelper.atan2(dz, dx) * (180.0 / Math.PI) - 90.0).toFloat()
                    val horiz = sqrt(dx * dx + dz * dz)
                    val pitch = (-(MathHelper.atan2(dy, horiz) * (180.0 / Math.PI))).toFloat()
                    entity.yaw = yaw
                    entity.bodyYaw = yaw
                    entity.headYaw = yaw
                    entity.pitch = pitch
                }
            }
        }

        ServerPlayNetworking.registerGlobalReceiver(END_PACKET_ID) { server, player, _, buf, _ ->
            val entityId = buf.readInt()
            server.execute {
                val entity = player.world.getEntityById(entityId)
                if (entity is MobEntity) {
                    entity.setAiDisabled(false)
                }
            }
        }
    }
}
