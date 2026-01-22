package com.sh20fk.triadamira.npc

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

class MarcusNPC(entityType: EntityType<out PassiveEntity>, world: World) : StoryNPC(entityType, world) {

    init {
        customName = Text.literal("Маркус")
        skinName = "marcus"
    }

    override fun getCurrentDialogue(): Dialogue {
        return marcusIntro
    }

    companion object {
        val ENTITY_TYPE: EntityType<MarcusNPC> = createEntityType()

        fun createEntityType(): EntityType<MarcusNPC> {
            return EntityType.Builder.create(::MarcusNPC, SpawnGroup.CREATURE)
                .setDimensions(0.6f, 1.8f)
                .build(Identifier("triadamira", "marcus_npc").toString())
        }

        fun createMobAttributes(): DefaultAttributeContainer.Builder {
            return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
        }

        private val marcusGood = Dialogue(
            id = "marcus_good",
            npcName = "Маркус",
            text = "Отлично. Если что, я рядом.",
            emotion = NPCEmotion.HAPPY,
            choices = listOf(
                DialogueChoice(text = "Понял.", nextDialogue = null)
            )
        )

        private val marcusDream = Dialogue(
            id = "marcus_dream",
            npcName = "Маркус",
            text = "Сны сейчас цепкие. Держись, не показывай страх.",
            emotion = NPCEmotion.SAD,
            choices = listOf(
                DialogueChoice(text = "Постараюсь.", nextDialogue = null)
            )
        )

        private val marcusIntro = Dialogue(
            id = "marcus_intro",
            npcName = "Маркус",
            text = "Эй, ты как? Завод давит на всех.",
            emotion = NPCEmotion.NEUTRAL,
            choices = listOf(
                DialogueChoice(text = "Все нормально.", nextDialogue = marcusGood),
                DialogueChoice(text = "Сон был странный.", nextDialogue = marcusDream)
            )
        )
    }
}
