package com.sh20fk.triadamira.reputation

import com.sh20fk.triadamira.network.ReputationNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.server.network.ServerPlayerEntity
import java.util.UUID

object ReputationManager {
    private val profiles: MutableMap<UUID, ReputationProfile> = mutableMapOf()

    fun registerServer() {
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ ->
            val player = handler.player
            val saved = ReputationSaveData.get(player.server).getProfile(player.uuid)
            if (saved != null) {
                profiles[player.uuid] = saved
                ReputationNetworking.sendSync(player, saved)
            } else {
                val profile = ReputationProfile()
                profiles[player.uuid] = profile
                ReputationNetworking.sendSync(player, profile)
                persist(player)
            }
        }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, _ ->
            profiles.remove(handler.player.uuid)
        }
    }

    fun getNpcReputation(player: ServerPlayerEntity, npcId: String): Int {
        return getProfile(player).getNpc(npcId)
    }

    fun getFactionReputation(player: ServerPlayerEntity, factionId: String): Int {
        return getProfile(player).getFaction(factionId)
    }

    fun adjustNpc(player: ServerPlayerEntity, npcId: String, delta: Int) {
        val profile = getProfile(player)
        val value = (profile.getNpc(npcId) + delta).coerceIn(-100, 100)
        profile.setNpc(npcId, value)
        persist(player)
        ReputationNetworking.sendSync(player, profile)
    }

    fun adjustFaction(player: ServerPlayerEntity, factionId: String, delta: Int) {
        val profile = getProfile(player)
        val value = (profile.getFaction(factionId) + delta).coerceIn(-100, 100)
        profile.setFaction(factionId, value)
        persist(player)
        ReputationNetworking.sendSync(player, profile)
    }

    fun applyReaction(player: ServerPlayerEntity, npcId: String, reaction: ReputationReaction) {
        if (reaction.npcDelta != 0) {
            adjustNpc(player, npcId, reaction.npcDelta)
        }
        reaction.factionDelta.forEach { (faction, delta) ->
            if (delta != 0) {
                adjustFaction(player, faction.id, delta)
            }
        }
    }

    private fun getProfile(player: ServerPlayerEntity): ReputationProfile {
        return profiles.getOrPut(player.uuid) { ReputationProfile() }
    }

    private fun persist(player: ServerPlayerEntity) {
        ReputationSaveData.get(player.server).setProfile(player.uuid, getProfile(player))
    }
}
