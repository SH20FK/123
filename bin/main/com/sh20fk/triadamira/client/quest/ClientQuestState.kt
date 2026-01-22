package com.sh20fk.triadamira.client.quest

import com.sh20fk.triadamira.quest.QuestState
import com.sh20fk.triadamira.quest.QuestStatus

object ClientQuestState {
    private val quests: MutableMap<String, QuestState> = mutableMapOf()
    private var trackedQuestId: String? = null

    fun setAll(states: List<QuestState>) {
        quests.clear()
        states.forEach { quests[it.questId] = it }
        val tracked = trackedQuestId
        if (tracked != null) {
            val state = quests[tracked]
            if (state == null || state.status == QuestStatus.COMPLETED) {
                trackedQuestId = null
            }
        }
    }

    fun getAll(): List<QuestState> = quests.values.toList()

    fun get(questId: String): QuestState? = quests[questId]

    fun getTrackedQuest(): QuestState? {
        val id = trackedQuestId ?: return null
        val state = quests[id] ?: return null
        return if (state.status == QuestStatus.COMPLETED) null else state
    }

    fun setTrackedQuest(questId: String) {
        val state = quests[questId] ?: return
        if (state.status == QuestStatus.COMPLETED) return
        trackedQuestId = questId
    }

    fun clearTrackedQuest() {
        trackedQuestId = null
    }
}
