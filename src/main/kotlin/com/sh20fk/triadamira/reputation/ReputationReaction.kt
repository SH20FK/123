package com.sh20fk.triadamira.reputation

data class ReputationReaction(
    val visual: String,
    val line: String,
    val npcDelta: Int,
    val factionDelta: Map<ReputationFaction, Int> = emptyMap()
)
