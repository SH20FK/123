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

class KainNPC(entityType: EntityType<out PassiveEntity>, world: World) : StoryNPC(entityType, world) {

    init {
        customName = Text.literal("Каин")
        skinName = "kain"
    }

    override fun getCurrentDialogue(): Dialogue {
        return kainIntro
    }

    companion object {
        val ENTITY_TYPE: EntityType<KainNPC> = createEntityType()

        fun createEntityType(): EntityType<KainNPC> {
            return EntityType.Builder.create(::KainNPC, SpawnGroup.CREATURE)
                .setDimensions(0.6f, 1.8f)
                .build(Identifier("triadamira", "kain_npc").toString())
        }

        fun createMobAttributes(): DefaultAttributeContainer.Builder {
            return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
        }

        private val kainThreat = Dialogue(
            id = "kain_threat",
            npcName = "Каин",
            text = "Сомнения — это слабость. Решайся.",
            emotion = NPCEmotion.ANGRY,
            choices = listOf(
                DialogueChoice(text = "Понял.", nextDialogue = null)
            )
        )

        private val kainIntro = Dialogue(
            id = "kain_intro",
            npcName = "Каин",
            text = "Триада не терпит колебаний. Ты с нами или против?",
            emotion = NPCEmotion.NEUTRAL,
            choices = listOf(
                DialogueChoice(text = "Я слушаю.", nextDialogue = kainThreat),
                DialogueChoice(text = "Мне нужно подумать.", nextDialogue = null)
            )
        )
    }
}
