package com.sh20fk.triadamira.engine

import net.minecraft.entity.LivingEntity
import net.minecraft.nbt.NbtCompound

object EmotionManager {
    private const val EMOTION_KEY = "triadamira_emotion"

    fun setEmotion(npc: LivingEntity, emotion: NPCEmotion) {
        val nbt = NbtCompound()
        npc.writeCustomDataToNbt(nbt)
        nbt.putString(EMOTION_KEY, emotion.name)
        npc.readCustomDataFromNbt(nbt)

        // Placeholder for texture/model swap logic.
    }

    fun getEmotion(npc: LivingEntity): NPCEmotion {
        val nbt = NbtCompound()
        npc.writeCustomDataToNbt(nbt)
        val stored = nbt.getString(EMOTION_KEY)
        return NPCEmotion.values().firstOrNull { it.name == stored } ?: NPCEmotion.NEUTRAL
    }
}
