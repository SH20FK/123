package com.sh20fk.triadamira.quest

data class QuestObjectiveState(
    val id: String,
    var progress: Int = 0,
    var completed: Boolean = false
)
