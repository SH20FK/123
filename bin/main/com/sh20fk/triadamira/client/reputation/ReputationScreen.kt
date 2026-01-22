package com.sh20fk.triadamira.client.reputation

import com.sh20fk.triadamira.reputation.ReputationFaction
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.text.Text

class ReputationScreen : Screen(Text.translatable("screen.triadamira.reputation.title")) {
    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context)
        val width = context.scaledWindowWidth
        val height = context.scaledWindowHeight

        val panelWidth = 360
        val panelHeight = 200
        val panelX = (width - panelWidth) / 2
        val panelY = (height - panelHeight) / 2

        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xCC1E141F.toInt())
        context.drawBorder(panelX, panelY, panelWidth, panelHeight, 0xFFFF4D6D.toInt())

        context.drawText(
            textRenderer,
            Text.translatable("screen.triadamira.reputation.title"),
            panelX + 16,
            panelY + 12,
            0xFFFFE5E5.toInt(),
            true
        )

        val entries = listOf(
            ReputationFaction.SYNDICATE,
            ReputationFaction.RIFT,
            ReputationFaction.OBSERVERS
        )

        val barWidth = 220
        val barHeight = 12
        val startY = panelY + 50
        val rowGap = 46

        entries.forEachIndexed { index, faction ->
            val rowY = startY + index * rowGap
            val value = ClientReputationState.getFactionReputation(faction.id)
            val percent = ((value + 100).coerceIn(0, 200)) / 200.0f
            val fill = (barWidth * percent).toInt()

            context.drawText(
                textRenderer,
                Text.translatable("faction.triadamira.${faction.id}"),
                panelX + 16,
                rowY,
                0xFFDDDDDD.toInt(),
                false
            )

            val barX = panelX + 120
            val barY = rowY + 3
            context.fill(barX, barY, barX + barWidth, barY + barHeight, 0x55333333)
            context.fill(barX, barY, barX + fill, barY + barHeight, 0xFFFF4D6D.toInt())
            context.drawBorder(barX, barY, barWidth, barHeight, 0xAA8A3D5D.toInt())

            context.drawText(
                textRenderer,
                value.toString(),
                barX + barWidth + 10,
                rowY,
                0xFFAAAAAA.toInt(),
                false
            )
        }

        super.render(context, mouseX, mouseY, delta)
    }

    override fun shouldPause(): Boolean {
        return false
    }
}
