package com.sh20fk.triadamira.reputation

import net.minecraft.entity.player.PlayerEntity
import net.minecraft.server.network.ServerPlayerEntity

object ReputationAccess {
    fun getNpcReputation(player: PlayerEntity, npcId: String): Int {
        return if (player.world.isClient) {
            getClientNpcReputation(npcId)
        } else {
            val serverPlayer = player as? ServerPlayerEntity ?: return 0
            ReputationManager.getNpcReputation(serverPlayer, npcId)
        }
    }

    fun getFactionReputation(player: PlayerEntity, factionId: String): Int {
        return if (player.world.isClient) {
            getClientFactionReputation(factionId)
        } else {
            val serverPlayer = player as? ServerPlayerEntity ?: return 0
            ReputationManager.getFactionReputation(serverPlayer, factionId)
        }
    }

    private fun getClientNpcReputation(npcId: String): Int {
        return try {
            val clazz = Class.forName("com.sh20fk.triadamira.client.reputation.ClientReputationState")
            val instance = clazz.getField("INSTANCE").get(null)
            val method = clazz.getMethod("getNpcReputation", String::class.java)
            method.invoke(instance, npcId) as Int
        } catch (_: Exception) {
            0
        }
    }

    private fun getClientFactionReputation(factionId: String): Int {
        return try {
            val clazz = Class.forName("com.sh20fk.triadamira.client.reputation.ClientReputationState")
            val instance = clazz.getField("INSTANCE").get(null)
            val method = clazz.getMethod("getFactionReputation", String::class.java)
            method.invoke(instance, factionId) as Int
        } catch (_: Exception) {
            0
        }
    }
}
