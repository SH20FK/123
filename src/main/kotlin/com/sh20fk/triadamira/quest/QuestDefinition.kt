package com.sh20fk.triadamira.quest

data class QuestDefinition(
    val id: String,
    val title: String,
    val giver: String,
    val description: String,
    val objectives: List<QuestObjectiveDefinition>
)
