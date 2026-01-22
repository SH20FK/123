package com.sh20fk.triadamira.reputation

import net.minecraft.nbt.NbtCompound
import net.minecraft.nbt.NbtElement
import net.minecraft.nbt.NbtList
import net.minecraft.server.MinecraftServer
import net.minecraft.world.PersistentState
import java.util.UUID

class ReputationSaveData : PersistentState() {
    private val repByPlayer: MutableMap<UUID, ReputationProfile> = mutableMapOf()

    fun getProfile(uuid: UUID): ReputationProfile? = repByPlayer[uuid]

    fun setProfile(uuid: UUID, profile: ReputationProfile) {
        repByPlayer[uuid] = profile
        markDirty()
    }

    override fun writeNbt(nbt: NbtCompound): NbtCompound {
        val playersList = NbtList()
        repByPlayer.forEach { (uuid, profile) ->
            val playerTag = NbtCompound()
            playerTag.putUuid("uuid", uuid)

            val npcTag = NbtCompound()
            profile.npc.forEach { (id, value) ->
                npcTag.putInt(id, value)
            }
            playerTag.put("npc", npcTag)

            val factionTag = NbtCompound()
            profile.factions.forEach { (id, value) ->
                factionTag.putInt(id, value)
            }
            playerTag.put("factions", factionTag)

            playersList.add(playerTag)
        }
        nbt.put("players", playersList)
        return nbt
    }

    companion object {
        private const val DATA_NAME = "triadamira_reputation"

        fun get(server: MinecraftServer): ReputationSaveData {
            val manager = server.overworld.persistentStateManager
            return manager.getOrCreate({ nbt -> fromNbt(nbt) }, { ReputationSaveData() }, DATA_NAME)
        }

        private fun fromNbt(nbt: NbtCompound): ReputationSaveData {
            val data = ReputationSaveData()
            val playersList = nbt.getList("players", NbtElement.COMPOUND_TYPE.toInt())
            for (i in 0 until playersList.size) {
                val playerTag = playersList.getCompound(i)
                val uuid = playerTag.getUuid("uuid")
                val profile = ReputationProfile()

                val npcTag = playerTag.getCompound("npc")
                npcTag.keys.forEach { key ->
                    profile.npc[key] = npcTag.getInt(key)
                }

                val factionTag = playerTag.getCompound("factions")
                factionTag.keys.forEach { key ->
                    profile.factions[key] = factionTag.getInt(key)
                }

                data.repByPlayer[uuid] = profile
            }
            return data
        }
    }
}
