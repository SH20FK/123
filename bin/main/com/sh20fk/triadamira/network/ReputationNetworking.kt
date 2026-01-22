package com.sh20fk.triadamira.network

import com.sh20fk.triadamira.client.reputation.ClientReputationState
import com.sh20fk.triadamira.reputation.ReputationProfile
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Identifier

object ReputationNetworking {
    val SYNC_PACKET_ID: Identifier = Identifier("triadamira", "reputation_sync")

    fun sendSync(player: ServerPlayerEntity, profile: ReputationProfile) {
        val buf = PacketByteBufs.create()
        buf.writeInt(profile.npc.size)
        profile.npc.forEach { (id, value) ->
            buf.writeString(id)
            buf.writeInt(value)
        }
        buf.writeInt(profile.factions.size)
        profile.factions.forEach { (id, value) ->
            buf.writeString(id)
            buf.writeInt(value)
        }
        ServerPlayNetworking.send(player, SYNC_PACKET_ID, buf)
    }

    fun registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_PACKET_ID) { client, _, buf, _ ->
            val npcCount = buf.readInt()
            val npcMap = mutableMapOf<String, Int>()
            repeat(npcCount) {
                val id = buf.readString()
                val value = buf.readInt()
                npcMap[id] = value
            }
            val factionCount = buf.readInt()
            val factionMap = mutableMapOf<String, Int>()
            repeat(factionCount) {
                val id = buf.readString()
                val value = buf.readInt()
                factionMap[id] = value
            }
            client.execute {
                ClientReputationState.setAll(npcMap, factionMap)
            }
        }
    }
}
