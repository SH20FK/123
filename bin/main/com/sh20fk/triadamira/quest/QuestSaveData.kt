package com.sh20fk.triadamira.quest

import net.minecraft.nbt.NbtCompound
import net.minecraft.nbt.NbtElement
import net.minecraft.nbt.NbtList
import net.minecraft.server.MinecraftServer
import net.minecraft.server.world.ServerWorld
import net.minecraft.world.PersistentState
import java.util.UUID

class QuestSaveData : PersistentState() {
    private val playerQuests: MutableMap<UUID, MutableMap<String, QuestState>> = mutableMapOf()

    fun getPlayerQuests(playerId: UUID): MutableMap<String, QuestState> {
        return playerQuests.getOrPut(playerId) { mutableMapOf() }
    }

    override fun writeNbt(nbt: NbtCompound): NbtCompound {
        val players = NbtList()
        playerQuests.forEach { (uuid, quests) ->
            val playerTag = NbtCompound()
            playerTag.putUuid("uuid", uuid)
            val questList = NbtList()
            quests.values.forEach { quest ->
                val questTag = NbtCompound()
                questTag.putString("id", quest.questId)
                questTag.putString("status", quest.status.name)
                val objList = NbtList()
                quest.objectives.forEach { obj ->
                    val objTag = NbtCompound()
                    objTag.putString("id", obj.id)
                    objTag.putInt("progress", obj.progress)
                    objTag.putBoolean("completed", obj.completed)
                    objList.add(objTag)
                }
                questTag.put("objectives", objList)
                questList.add(questTag)
            }
            playerTag.put("quests", questList)
            players.add(playerTag)
        }
        nbt.put("players", players)
        return nbt
    }

    companion object {
        private const val DATA_ID = "triadamira_quests"

        fun get(server: MinecraftServer): QuestSaveData {
            val world = server.overworld
            return world.persistentStateManager.getOrCreate(
                { fromNbt(it) },
                { QuestSaveData() },
                DATA_ID
            )
        }

        private fun fromNbt(nbt: NbtCompound): QuestSaveData {
            val data = QuestSaveData()
            val players = nbt.getList("players", NbtElement.COMPOUND_TYPE.toInt())
            for (i in 0 until players.size) {
                val playerTag = players.getCompound(i)
                val uuid = playerTag.getUuid("uuid")
                val quests = mutableMapOf<String, QuestState>()
                val questList = playerTag.getList("quests", NbtElement.COMPOUND_TYPE.toInt())
                for (q in 0 until questList.size) {
                    val questTag = questList.getCompound(q)
                    val questId = questTag.getString("id")
                    val status = runCatching { QuestStatus.valueOf(questTag.getString("status")) }
                        .getOrDefault(QuestStatus.ACTIVE)
                    val objectives = mutableListOf<QuestObjectiveState>()
                    val objList = questTag.getList("objectives", NbtElement.COMPOUND_TYPE.toInt())
                    for (o in 0 until objList.size) {
                        val objTag = objList.getCompound(o)
                        objectives.add(
                            QuestObjectiveState(
                                id = objTag.getString("id"),
                                progress = objTag.getInt("progress"),
                                completed = objTag.getBoolean("completed")
                            )
                        )
                    }
                    quests[questId] = QuestState(questId, status, objectives)
                }
                data.playerQuests[uuid] = quests
            }
            return data
        }
    }
}
