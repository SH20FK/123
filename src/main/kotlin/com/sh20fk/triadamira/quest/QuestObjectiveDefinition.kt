package com.sh20fk.triadamira.quest

data class QuestObjectiveDefinition(
    val id: String,
    val description: String,
    val target: Int,
    val itemId: String? = null,
    val trackInventory: Boolean = false,
    val completeOnInventory: Boolean = false,
    val eventType: QuestEventType? = null,
    val eventTargetId: String? = null
)
