package com.sh20fk.triadamira.quest

import com.sh20fk.triadamira.network.QuestNetworking
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.registry.Registries
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Identifier
import java.util.UUID

object QuestManager {
    private const val INVENTORY_TICK_INTERVAL = 10
    private var tickCounter = 0
    private val lastBiomeByPlayer: MutableMap<UUID, String> = mutableMapOf()

    fun registerServer() {
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ ->
            syncToPlayer(handler.player)
        }

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register { _, entity, killedEntity ->
            if (entity is ServerPlayerEntity) {
                val entityId = Registries.ENTITY_TYPE.getId(killedEntity.type).toString()
                handleEventKill(entity, entityId)
            }
        }

        ServerTickEvents.END_SERVER_TICK.register { server ->
            tickCounter++
            if (tickCounter % INVENTORY_TICK_INTERVAL == 0) {
                server.playerManager.playerList.forEach { player ->
                    updateInventoryObjectives(player)
                    checkBiomeChange(player)
                }
            }
        }
    }

    fun giveQuest(player: ServerPlayerEntity, questId: String) {
        val definition = QuestRegistry.get(questId) ?: return
        val data = QuestSaveData.get(player.server)
        val quests = data.getPlayerQuests(player.uuid)
        if (quests.containsKey(questId)) {
            syncToPlayer(player)
            return
        }

        val state = QuestState(
            questId = questId,
            status = QuestStatus.ACTIVE,
            objectives = definition.objectives.map { QuestObjectiveState(it.id) }.toMutableList()
        )
        quests[questId] = state
        data.markDirty()

        updateInventoryObjectives(player)
        syncToPlayer(player)
        QuestNetworking.sendNotification(player, "Новый квест", definition.title)
    }

    fun updateObjective(player: ServerPlayerEntity, questId: String, objectiveId: String, amount: Int) {
        val definition = QuestRegistry.get(questId) ?: return
        val state = getQuestState(player, questId) ?: return
        val objectiveDef = definition.objectives.firstOrNull { it.id == objectiveId } ?: return
        val objectiveState = state.objectives.firstOrNull { it.id == objectiveId } ?: return

        if (objectiveState.completed) return

        objectiveState.progress = (objectiveState.progress + amount).coerceAtMost(objectiveDef.target)
        if (objectiveState.progress >= objectiveDef.target) {
            objectiveState.completed = true
        }

        updateQuestStatusIfNeeded(player, definition, state)
        markDirty(player)
        syncToPlayer(player)
    }

    fun isCompleted(player: ServerPlayerEntity, questId: String): Boolean {
        val state = getQuestState(player, questId) ?: return false
        return state.status == QuestStatus.COMPLETED
    }

    fun getQuestState(player: ServerPlayerEntity, questId: String): QuestState? {
        val data = QuestSaveData.get(player.server)
        return data.getPlayerQuests(player.uuid)[questId]
    }

    fun getAllQuestStates(player: ServerPlayerEntity): List<QuestState> {
        val data = QuestSaveData.get(player.server)
        val quests = data.getPlayerQuests(player.uuid)
        var changed = false
        for (state in quests.values) {
            val definition = QuestRegistry.get(state.questId) ?: continue
            if (ensureObjectives(definition, state)) {
                changed = true
            }
        }
        if (changed) {
            data.markDirty()
        }
        return quests.values.toList()
    }

    private fun updateInventoryObjectives(player: ServerPlayerEntity) {
        val data = QuestSaveData.get(player.server)
        val quests = data.getPlayerQuests(player.uuid)
        var changed = false
        for (state in quests.values) {
            val definition = QuestRegistry.get(state.questId) ?: continue
            for (def in definition.objectives) {
                if (!def.trackInventory || def.itemId == null) continue
                val objectiveState = state.objectives.firstOrNull { it.id == def.id } ?: continue
                val item = Registries.ITEM.get(Identifier(def.itemId))
                val count = player.inventory.count(item)
                val newProgress = count.coerceAtMost(def.target)
                if (objectiveState.progress != newProgress) {
                    objectiveState.progress = newProgress
                    changed = true
                }
                if (def.completeOnInventory && objectiveState.progress >= def.target && !objectiveState.completed) {
                    objectiveState.completed = true
                    changed = true
                }
            }
            if (updateQuestStatusIfNeeded(player, definition, state)) {
                changed = true
            }
        }
        if (changed) {
            data.markDirty()
            syncToPlayer(player)
        }
    }

    private fun handleEventKill(player: ServerPlayerEntity, entityId: String) {
        val quests = QuestSaveData.get(player.server).getPlayerQuests(player.uuid)
        for (state in quests.values) {
            val definition = QuestRegistry.get(state.questId) ?: continue
            for (def in definition.objectives) {
                if (def.eventType != QuestEventType.KILL_ENTITY) continue
                if (def.eventTargetId != null && def.eventTargetId != entityId) continue
                val objState = state.objectives.firstOrNull { it.id == def.id } ?: continue
                if (objState.completed) continue
                objState.progress = (objState.progress + 1).coerceAtMost(def.target)
                if (objState.progress >= def.target) {
                    objState.completed = true
                }
                updateQuestStatusIfNeeded(player, definition, state)
                markDirty(player)
                syncToPlayer(player)
            }
        }
    }

    private fun checkBiomeChange(player: ServerPlayerEntity) {
        val biomeKey = player.serverWorld.getBiome(player.blockPos).key.orElse(null) ?: return
        val biomeId = biomeKey.value.toString()
        val lastBiome = lastBiomeByPlayer[player.uuid]
        if (lastBiome == biomeId) return
        lastBiomeByPlayer[player.uuid] = biomeId
        handleEventEnterBiome(player, biomeId)
    }

    private fun handleEventEnterBiome(player: ServerPlayerEntity, biomeId: String) {
        val quests = QuestSaveData.get(player.server).getPlayerQuests(player.uuid)
        for (state in quests.values) {
            val definition = QuestRegistry.get(state.questId) ?: continue
            for (def in definition.objectives) {
                if (def.eventType != QuestEventType.ENTER_BIOME) continue
                if (def.eventTargetId != null && def.eventTargetId != biomeId) continue
                val objState = state.objectives.firstOrNull { it.id == def.id } ?: continue
                if (objState.completed) continue
                objState.progress = (objState.progress + 1).coerceAtMost(def.target)
                if (objState.progress >= def.target) {
                    objState.completed = true
                }
                updateQuestStatusIfNeeded(player, definition, state)
                markDirty(player)
                syncToPlayer(player)
            }
        }
    }

    private fun updateQuestStatusIfNeeded(
        player: ServerPlayerEntity,
        definition: QuestDefinition,
        state: QuestState
    ): Boolean {
        if (state.status == QuestStatus.COMPLETED) return false
        val allCompleted = state.objectives.all { it.completed }
        if (allCompleted) {
            state.status = QuestStatus.COMPLETED
            QuestNetworking.sendNotification(player, "Квест завершен", definition.title)
            return true
        }
        return false
    }

    private fun ensureObjectives(definition: QuestDefinition, state: QuestState): Boolean {
        var changed = false
        for (def in definition.objectives) {
            val exists = state.objectives.any { it.id == def.id }
            if (!exists) {
                state.objectives.add(QuestObjectiveState(def.id))
                changed = true
            }
        }
        return changed
    }

    private fun syncToPlayer(player: ServerPlayerEntity) {
        QuestNetworking.sendSync(player, getAllQuestStates(player))
    }

    private fun markDirty(player: ServerPlayerEntity) {
        QuestSaveData.get(player.server).markDirty()
    }
}
