package com.sh20fk.triadamira.network

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Identifier

object QuestActionNetworking {
    private val ACTION_PACKET_ID: Identifier = Identifier("triadamira", "quest_action")

    fun registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(ACTION_PACKET_ID) { server, player, _, buf, _ ->
            val actionId = buf.readString()
            server.execute {
                handleAction(player, actionId)
            }
        }
    }

    fun send(actionId: String) {
        val buf = PacketByteBufs.create()
        buf.writeString(actionId)
        ClientPlayNetworking.send(ACTION_PACKET_ID, buf)
    }

    @Suppress("UNUSED_PARAMETER")
    private fun handleAction(player: ServerPlayerEntity, actionId: String) {
        // Placeholder for future server-side quest actions.
        if (actionId == "quest_menu_open") {
            return
        }
    }
}
