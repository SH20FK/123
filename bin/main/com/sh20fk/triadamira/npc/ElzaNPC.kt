package com.sh20fk.triadamira.npc

import com.sh20fk.triadamira.engine.ChoiceRequirement
import com.sh20fk.triadamira.engine.Dialogue
import com.sh20fk.triadamira.engine.DialogueChoice
import com.sh20fk.triadamira.engine.NPCEmotion
import net.minecraft.entity.EntityType
import net.minecraft.entity.SpawnGroup
import net.minecraft.entity.attribute.DefaultAttributeContainer
import net.minecraft.entity.attribute.EntityAttributes
import net.minecraft.entity.mob.MobEntity
import net.minecraft.entity.passive.PassiveEntity
import net.minecraft.text.Text
import net.minecraft.util.Identifier
import net.minecraft.world.World

class ElzaNPC(entityType: EntityType<out PassiveEntity>, world: World) : StoryNPC(entityType, world) {

    init {
        customName = Text.literal("Эльза")
        skinName = "elza"
    }

    override fun getCurrentDialogue(): Dialogue {
        return elzaFirstMeeting
    }

    companion object {
        val ENTITY_TYPE: EntityType<ElzaNPC> = createEntityType()

        fun createEntityType(): EntityType<ElzaNPC> {
            return EntityType.Builder.create(::ElzaNPC, SpawnGroup.CREATURE)
                .setDimensions(0.6f, 1.8f)
                .build(Identifier("triadamira", "elza_npc").toString())
        }

        fun createMobAttributes(): DefaultAttributeContainer.Builder {
            return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
        }

        private val elzaGood = Dialogue(
            id = "elza_good",
            npcName = "Эльза",
            text = "Хорошо, что все в порядке. Не теряйся ночью.",
            emotion = NPCEmotion.HAPPY,
            choices = listOf(
                DialogueChoice(text = "До встречи!", nextDialogue = null)
            )
        )

        private val elzaThanks = Dialogue(
            id = "elza_thanks",
            npcName = "Эльза",
            text = "Спасибо. Теперь можно печь хлеб. Береги себя.",
            emotion = NPCEmotion.HAPPY,
            choices = emptyList()
        )

        private val elzaBad = Dialogue(
            id = "elza_bad",
            npcName = "Эльза",
            text = "Сны сейчас странные. Если можешь, помоги мне с пшеницей.",
            emotion = NPCEmotion.CURIOUS,
            choices = listOf(
                DialogueChoice(text = "Я принесу пшеницу.", nextDialogue = null),
                DialogueChoice(
                    text = "Вот твоя пшеница.",
                    requirement = ChoiceRequirement.HasItem("minecraft:wheat", 5),
                    serverActionId = "elza_wheat_turnin",
                    nextDialogue = elzaThanks
                )
            )
        )

        val elzaFirstMeeting = Dialogue(
            id = "elza_first",
            npcName = "Эльза",
            text = "Эй, бледный! Ты какой! Не выспался?",
            emotion = NPCEmotion.CURIOUS,
            choices = listOf(
                DialogueChoice(
                    text = "Все нормально.",
                    nextDialogue = elzaGood
                ),
                DialogueChoice(
                    text = "Странный сон приснился.",
                    serverActionId = "elza_wheat_start",
                    nextDialogue = elzaBad
                )
            )
        )
    }
}
