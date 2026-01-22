package com.sh20fk.triadamira.network

import com.sh20fk.triadamira.client.quest.ClientQuestState
import com.sh20fk.triadamira.client.quest.QuestNotificationManager
import com.sh20fk.triadamira.quest.QuestState
import com.sh20fk.triadamira.quest.QuestStatus
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Identifier

object QuestNetworking {
    val SYNC_PACKET_ID: Identifier = Identifier("triadamira", "quest_sync")
    val NOTIFY_PACKET_ID: Identifier = Identifier("triadamira", "quest_notify")
    val REQUEST_SYNC_PACKET_ID: Identifier = Identifier("triadamira", "quest_request_sync")

    fun registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(REQUEST_SYNC_PACKET_ID) { server, player, _, _, _ ->
            server.execute {
                val quests = com.sh20fk.triadamira.quest.QuestManager.getAllQuestStates(player)
                sendSync(player, quests)
            }
        }
    }

    fun registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_PACKET_ID) { client, _, buf, _ ->
            val count = buf.readInt()
            val states = mutableListOf<QuestState>()
            repeat(count) {
                val questId = buf.readString()
                val status = QuestStatus.valueOf(buf.readString())
                val objCount = buf.readInt()
                val objectives = mutableListOf<com.sh20fk.triadamira.quest.QuestObjectiveState>()
                repeat(objCount) {
                    val objId = buf.readString()
                    val progress = buf.readInt()
                    val completed = buf.readBoolean()
                    objectives.add(com.sh20fk.triadamira.quest.QuestObjectiveState(objId, progress, completed))
                }
                states.add(QuestState(questId, status, objectives))
            }
            client.execute {
                ClientQuestState.setAll(states)
            }
        }

        ClientPlayNetworking.registerGlobalReceiver(NOTIFY_PACKET_ID) { client, _, buf, _ ->
            val title = buf.readString()
            val text = buf.readString()
            client.execute {
                QuestNotificationManager.show(title, text)
            }
        }
    }

    fun sendSync(player: ServerPlayerEntity, states: List<QuestState>) {
        val buf = PacketByteBufs.create()
        buf.writeInt(states.size)
        states.forEach { state ->
            buf.writeString(state.questId)
            buf.writeString(state.status.name)
            buf.writeInt(state.objectives.size)
            state.objectives.forEach { obj ->
                buf.writeString(obj.id)
                buf.writeInt(obj.progress)
                buf.writeBoolean(obj.completed)
            }
        }
        ServerPlayNetworking.send(player, SYNC_PACKET_ID, buf)
    }

    fun sendNotification(player: ServerPlayerEntity, title: String, text: String) {
        val buf = PacketByteBufs.create()
        buf.writeString(title)
        buf.writeString(text)
        ServerPlayNetworking.send(player, NOTIFY_PACKET_ID, buf)
    }

    fun requestSync() {
        ClientPlayNetworking.send(REQUEST_SYNC_PACKET_ID, PacketByteBufs.create())
    }
}
