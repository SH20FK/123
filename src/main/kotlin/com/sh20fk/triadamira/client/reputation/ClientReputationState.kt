package com.sh20fk.triadamira.client.reputation

object ClientReputationState {
    private val npcReputation: MutableMap<String, Int> = mutableMapOf()
    private val factionReputation: MutableMap<String, Int> = mutableMapOf()

    fun setAll(npc: Map<String, Int>, factions: Map<String, Int>) {
        npcReputation.clear()
        npcReputation.putAll(npc)
        factionReputation.clear()
        factionReputation.putAll(factions)
    }

    fun getNpcReputation(id: String): Int = npcReputation[id] ?: 0

    fun getFactionReputation(id: String): Int = factionReputation[id] ?: 0
}
