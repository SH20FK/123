package com.sh20fk.triadamira.network

import com.sh20fk.triadamira.reputation.ReputationManager
import com.sh20fk.triadamira.reputation.ReputationReactions
import com.sh20fk.triadamira.quest.QuestManager
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.item.Items
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.text.Text
import net.minecraft.util.Identifier

object DialogueActionNetworking {
    val ACTION_PACKET_ID: Identifier = Identifier("triadamira", "dialogue_action")

    fun registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(ACTION_PACKET_ID) { server, player, _, buf, _ ->
            val npcId = buf.readInt()
            val actionId = buf.readString()
            server.execute {
                handleAction(player, npcId, actionId)
            }
        }
    }

    fun send(actionId: String, npcId: Int) {
        val buf = PacketByteBufs.create()
        buf.writeInt(npcId)
        buf.writeString(actionId)
        ClientPlayNetworking.send(ACTION_PACKET_ID, buf)
    }

    @Suppress("UNUSED_PARAMETER")
    private fun handleAction(player: ServerPlayerEntity, npcId: Int, actionId: String) {
        when (actionId) {
            "elza_wheat_start" -> {
                QuestManager.giveQuest(player, "elza_wheat")
            }
            "elza_wheat_turnin" -> {
                if (player.inventory.count(Items.WHEAT) < 5) {
                    player.sendMessage(Text.literal("У тебя нет 5 пшеницы."), false)
                    return
                }
                QuestManager.giveQuest(player, "elza_wheat")
                removeItems(player, Items.WHEAT, 5)
                QuestManager.updateObjective(player, "elza_wheat", "deliver_wheat", 5)
                player.sendMessage(Text.literal("Эльза приняла пшеницу."), false)
            }
        }
        val action = ReputationReactions.getByAction(actionId)
        if (action != null) {
            ReputationManager.applyReaction(player, action.npcId, action.reaction)
        }
    }

    private fun removeItems(player: ServerPlayerEntity, item: net.minecraft.item.Item, count: Int) {
        var remaining = count
        val inventory = player.inventory
        for (slot in 0 until inventory.size()) {
            val stack = inventory.getStack(slot)
            if (stack.item != item) continue
            val take = minOf(remaining, stack.count)
            stack.decrement(take)
            remaining -= take
            if (remaining <= 0) break
        }
        inventory.markDirty()
    }
}
