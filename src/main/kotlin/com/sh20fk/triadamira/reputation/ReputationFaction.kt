package com.sh20fk.triadamira.reputation

enum class ReputationFaction(val id: String, val title: String) {
    SYNDICATE("syndicate", "Синдикат"),
    RIFT("rift", "Разлом"),
    OBSERVERS("observers", "Наблюдатели");

    companion object {
        fun fromId(id: String): ReputationFaction? = values().firstOrNull { it.id == id }
    }
}
