package com.sh20fk.triadamira.engine

import java.util.UUID

object PlayerKnowledge {
    private val knowledgeMap = mutableMapOf<UUID, MutableSet<String>>()
    
    fun learn(playerUuid: UUID, infoKey: String) {
        knowledgeMap.getOrPut(playerUuid) { mutableSetOf() }.add(infoKey)
    }
    
    fun knows(playerUuid: UUID, infoKey: String): Boolean {
        return knowledgeMap[playerUuid]?.contains(infoKey) ?: false
    }
    
    fun forget(playerUuid: UUID, infoKey: String) {
        knowledgeMap[playerUuid]?.remove(infoKey)
    }
    
    fun reset(playerUuid: UUID) {
        knowledgeMap.remove(playerUuid)
    }
}
