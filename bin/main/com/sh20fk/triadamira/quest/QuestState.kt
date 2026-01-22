package com.sh20fk.triadamira.quest

data class QuestState(
    val questId: String,
    var status: QuestStatus = QuestStatus.ACTIVE,
    val objectives: MutableList<QuestObjectiveState> = mutableListOf()
)
