package com.sh20fk.triadamira.client.quest

import com.sh20fk.triadamira.quest.QuestRegistry
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import kotlin.math.max
import kotlin.math.min

object QuestHudRenderer {
    private var anim = 0f

    fun tick() {
        val hasTracked = ClientQuestState.getTrackedQuest() != null
        anim = if (hasTracked) {
            min(1f, anim + 0.08f)
        } else {
            max(0f, anim - 0.08f)
        }
    }

    fun render(context: DrawContext) {
        if (anim <= 0f) return
        val state = ClientQuestState.getTrackedQuest() ?: return
        val definition = QuestRegistry.get(state.questId) ?: return
        val client = MinecraftClient.getInstance()

        val x = 16
        val y = 20
        val width = 220
        val baseHeight = 46
        val objectiveLines = definition.objectives.size
        val height = baseHeight + objectiveLines * 12

        val alpha = (anim * 200).toInt().coerceIn(0, 200)
        val bgColor = (alpha shl 24) or 0x1E141F
        val borderColor = (alpha shl 24) or 0xFF4D6D

        context.fill(x, y, x + width, y + height, bgColor)
        context.drawBorder(x, y, width, height, borderColor)

        context.drawText(
            client.textRenderer,
            definition.title,
            x + 10,
            y + 8,
            (alpha shl 24) or 0xFFE5E5,
            false
        )

        var lineY = y + 24
        definition.objectives.forEach { objDef ->
            val objState = state.objectives.firstOrNull { it.id == objDef.id }
            val progress = objState?.progress ?: 0
            val done = objState?.completed == true
            val marker = if (done) "[✓]" else "[ ]"
            val text = "$marker ${objDef.description} ($progress/${objDef.target})"
            context.drawText(
                client.textRenderer,
                text,
                x + 10,
                lineY,
                (alpha shl 24) or 0xDDDDDD,
                false
            )
            lineY += 12
        }
    }
}
