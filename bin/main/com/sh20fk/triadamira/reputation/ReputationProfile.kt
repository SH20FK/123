package com.sh20fk.triadamira.reputation

data class ReputationProfile(
    val npc: MutableMap<String, Int> = mutableMapOf(),
    val factions: MutableMap<String, Int> = mutableMapOf()
) {
    fun getNpc(id: String): Int = npc[id] ?: 0
    fun setNpc(id: String, value: Int) {
        npc[id] = value
    }

    fun getFaction(id: String): Int = factions[id] ?: 0
    fun setFaction(id: String, value: Int) {
        factions[id] = value
    }
}
