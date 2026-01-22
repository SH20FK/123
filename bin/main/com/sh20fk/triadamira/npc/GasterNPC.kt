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

class GasterNPC(entityType: EntityType<out PassiveEntity>, world: World) : StoryNPC(entityType, world) {

    init {
        customName = Text.literal("Гастер")
        skinName = "gaster"
    }

    override fun getCurrentDialogue(): Dialogue {
        return gasterIntro
    }

    companion object {
        val ENTITY_TYPE: EntityType<GasterNPC> = createEntityType()

        fun createEntityType(): EntityType<GasterNPC> {
            return EntityType.Builder.create(::GasterNPC, SpawnGroup.CREATURE)
                .setDimensions(0.6f, 1.8f)
                .build(Identifier("triadamira", "gaster_npc").toString())
        }

        fun createMobAttributes(): DefaultAttributeContainer.Builder {
            return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
        }

        private val gasterIntro = Dialogue(
            id = "gaster_intro",
            npcName = "Гастер",
            text = "Тут три стрелочки вверх ⬆️⬆️⬆️. Этого в доходяги!",
            emotion = NPCEmotion.NEUTRAL,
            choices = listOf(
                DialogueChoice(text = "Что?", nextDialogue = null),
                DialogueChoice(text = "Что?", nextDialogue = null)
            )
        )
    }
}
