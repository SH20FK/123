package com.sh20fk.triadamira.engine

import com.sh20fk.triadamira.quest.QuestManager
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.registry.Registries
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.Identifier

data class Dialogue(
    val id: String,
    val npcName: String,
    val text: String,
    val choices: List<DialogueChoice> = emptyList(),
    val emotion: NPCEmotion = NPCEmotion.NEUTRAL
)

data class DialogueChoice(
    val text: String,
    val nextDialogue: Dialogue? = null,
    val action: ((ServerPlayerEntity) -> Unit)? = null,
    val serverActionId: String? = null,
    val serverActionIds: List<String> = emptyList(),
    val requirement: ChoiceRequirement? = null
)

sealed class ChoiceRequirement {
    data class HasItem(val itemId: String, val count: Int = 1) : ChoiceRequirement()
    data class CompletedQuest(val questId: String) : ChoiceRequirement()
    data class KnowsInfo(val infoKey: String) : ChoiceRequirement()
    data class ReputationNpcAtLeast(val npcId: String, val value: Int) : ChoiceRequirement()
    data class ReputationFactionAtLeast(val factionId: String, val value: Int) : ChoiceRequirement()
    data class Custom(val check: (PlayerEntity) -> Boolean) : ChoiceRequirement()
}

fun DialogueChoice.isUnlocked(player: PlayerEntity): Boolean {
    return when (val req = requirement) {
        null -> true
        is ChoiceRequirement.HasItem -> {
            val item = Registries.ITEM.get(Identifier(req.itemId))
            player.inventory.count(item) >= req.count
        }
        is ChoiceRequirement.CompletedQuest -> {
            if (player is ServerPlayerEntity) {
                QuestManager.isCompleted(player, req.questId)
            } else {
                true
            }
        }
        is ChoiceRequirement.KnowsInfo -> {
            PlayerKnowledge.knows(player.uuid, req.infoKey)
        }
        is ChoiceRequirement.ReputationNpcAtLeast -> {
            com.sh20fk.triadamira.reputation.ReputationAccess.getNpcReputation(player, req.npcId) >= req.value
        }
        is ChoiceRequirement.ReputationFactionAtLeast -> {
            com.sh20fk.triadamira.reputation.ReputationAccess.getFactionReputation(player, req.factionId) >= req.value
        }
        is ChoiceRequirement.Custom -> {
            req.check(player)
        }
    }
}

enum class NPCEmotion(private val suffix: String) {
    NEUTRAL("neutral"),
    CURIOUS("curious"),
    HAPPY("smile"),
    SCARED("scared"),
    SAD("sad"),
    ANGRY("angry");

    val textureSuffix: String = "_$suffix"
    
    fun getTexturePath(npcName: String): Identifier {
        return Identifier("triadamira", "textures/entity/${npcName}${textureSuffix}.png")
    }
}
