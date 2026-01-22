package com.sh20fk.triadamira.client.quest

import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import kotlin.math.min

object QuestNotificationManager {
    private data class Notification(
        val title: String,
        val text: String,
        var age: Int = 0
    )

    private const val DURATION = 100
    private const val FADE_TICKS = 10
    private val notifications: ArrayDeque<Notification> = ArrayDeque()

    fun show(title: String, text: String) {
        notifications.addLast(Notification(title, text))
        if (notifications.size > 5) {
            notifications.removeFirst()
        }
    }

    fun tick() {
        val iterator = notifications.iterator()
        while (iterator.hasNext()) {
            val note = iterator.next()
            note.age++
            if (note.age > DURATION) {
                iterator.remove()
            }
        }
    }

    fun render(context: DrawContext) {
        if (notifications.isEmpty()) return
        val client = MinecraftClient.getInstance()
        val width = context.scaledWindowWidth
        val baseX = width - 240
        val startY = 20
        val gap = 6

        notifications.forEachIndexed { index, note ->
            val progressIn = min(1f, note.age / FADE_TICKS.toFloat())
            val progressOut = if (note.age > DURATION - FADE_TICKS) {
                (DURATION - note.age).coerceAtLeast(0) / FADE_TICKS.toFloat()
            } else {
                1f
            }
            val alpha = (progressIn * progressOut * 255).toInt().coerceIn(0, 255)
            val y = startY + index * (46 + gap)
            val slideX = (baseX + (1f - progressIn) * 40).toInt()

            val bgColor = (alpha shl 24) or 0x1E141F
            val borderColor = (alpha shl 24) or 0xFF4D6D

            context.fill(slideX, y, slideX + 220, y + 46, bgColor)
            context.drawBorder(slideX, y, 220, 46, borderColor)

            context.drawText(
                client.textRenderer,
                note.title,
                slideX + 10,
                y + 8,
                (alpha shl 24) or 0xFFE5E5,
                false
            )
            context.drawText(
                client.textRenderer,
                note.text,
                slideX + 10,
                y + 24,
                (alpha shl 24) or 0xDDDDDD,
                false
            )
        }
    }
}
