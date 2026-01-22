package com.sh20fk.triadamira.client.quest

import com.sh20fk.triadamira.quest.QuestRegistry
import com.sh20fk.triadamira.quest.QuestStatus
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.text.Text
import kotlin.math.max

class QuestScreen : Screen(Text.translatable("screen.triadamira.quests.title")) {
    private var scrollOffset = 0
    private var maxScroll = 0
    private var selectedQuestId: String? = null

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context)
        val width = context.scaledWindowWidth
        val height = context.scaledWindowHeight

        val panelWidth = 720
        val panelHeight = 420
        val panelX = (width - panelWidth) / 2
        val panelY = (height - panelHeight) / 2

        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xCC1E141F.toInt())
        context.drawBorder(panelX, panelY, panelWidth, panelHeight, 0xFFFF4D6D.toInt())

        context.drawText(
            textRenderer,
            Text.translatable("screen.triadamira.quests.title"),
            panelX + 16,
            panelY + 12,
            0xFFFFE5E5.toInt(),
            true
        )

        val listX = panelX + 20
        val listY = panelY + 40
        val listWidth = 300
        val listHeight = panelHeight - 60
        val rowHeight = 32

        val quests = ClientQuestState.getAll().sortedBy { it.questId }
        if (selectedQuestId == null && quests.isNotEmpty()) {
            selectedQuestId = quests.first().questId
        } else if (selectedQuestId != null && quests.none { it.questId == selectedQuestId }) {
            selectedQuestId = quests.firstOrNull()?.questId
        }

        maxScroll = max(0, quests.size * rowHeight - listHeight)
        scrollOffset = scrollOffset.coerceIn(0, maxScroll)

        context.enableScissor(listX, listY, listX + listWidth, listY + listHeight)
        quests.forEachIndexed { index, questState ->
            val y = listY + index * rowHeight - scrollOffset
            val def = QuestRegistry.get(questState.questId)
            val title = def?.title ?: questState.questId
            val isSelected = questState.questId == selectedQuestId
            val isCompleted = questState.status == QuestStatus.COMPLETED

            val bg = if (isSelected) 0x553A1F2E else 0x33282828
            context.fill(listX, y, listX + listWidth, y + rowHeight - 4, bg)
            context.drawBorder(listX, y, listWidth, rowHeight - 4, 0x552A1F2E)

            val prefix = if (isCompleted) "✓ " else ""
            val color = if (isCompleted) 0xFFCC5577.toInt() else 0xFFDDDDDD.toInt()
            context.drawText(
                textRenderer,
                prefix + title,
                listX + 10,
                y + 10,
                color,
                false
            )
        }
        context.disableScissor()

        val detailX = panelX + 340
        val detailY = panelY + 40
        val detailWidth = panelWidth - 360
        val detailHeight = panelHeight - 60
        context.fill(detailX, detailY, detailX + detailWidth, detailY + detailHeight, 0x22101010)
        context.drawBorder(detailX, detailY, detailWidth, detailHeight, 0xFF3A1F2E.toInt())

        val selected = selectedQuestId?.let { ClientQuestState.get(it) }
        if (selected != null) {
            val def = QuestRegistry.get(selected.questId)
            if (def != null) {
                context.drawText(
                    textRenderer,
                    def.title,
                    detailX + 12,
                    detailY + 12,
                    0xFFFF4D6D.toInt(),
                    false
                )
                context.drawText(
                    textRenderer,
                    "Квестодатель: ${def.giver}",
                    detailX + 12,
                    detailY + 30,
                    0xFFDDDDDD.toInt(),
                    false
                )
                val statusText = if (selected.status == QuestStatus.COMPLETED) "Завершён" else "Активен"
                context.drawText(
                    textRenderer,
                    "Статус: $statusText",
                    detailX + 12,
                    detailY + 44,
                    0xFFDDDDDD.toInt(),
                    false
                )

                var lineY = detailY + 70
                val wrappedDesc = wrapText(def.description, detailWidth - 24)
                wrappedDesc.forEach { line ->
                    context.drawText(textRenderer, line, detailX + 12, lineY, 0xFFDDDDDD.toInt(), false)
                    lineY += 12
                }

                lineY += 8
                context.drawText(textRenderer, "Цели", detailX + 12, lineY, 0xFFFF4D6D.toInt(), false)
                lineY += 16

                def.objectives.forEach { obj ->
                    val objState = selected.objectives.firstOrNull { it.id == obj.id }
                    val progress = objState?.progress ?: 0
                    val done = objState?.completed == true
                    val marker = if (done) "[✓]" else "[ ]"
                    val objText = "$marker ${obj.description} ($progress/${obj.target})"
                    context.drawText(textRenderer, objText, detailX + 12, lineY, 0xFFDDDDDD.toInt(), false)
                    lineY += 12
                }

                val tracked = ClientQuestState.getTrackedQuest()?.questId == selected.questId
                val canTrack = selected.status != QuestStatus.COMPLETED
                val buttonText = if (tracked) "Не отслеживать" else "Отслеживать"
                val buttonW = textRenderer.getWidth(buttonText) + 20
                val buttonH = 22
                val buttonX = detailX + detailWidth - buttonW - 12
                val buttonY = detailY + detailHeight - buttonH - 12
                val buttonColor = if (canTrack) 0xFF3A1F2E.toInt() else 0x55222222
                val borderColor = if (canTrack) 0xFFFF4D6D.toInt() else 0x88555555.toInt()

                context.fill(buttonX, buttonY, buttonX + buttonW, buttonY + buttonH, buttonColor)
                context.drawBorder(buttonX, buttonY, buttonW, buttonH, borderColor)
                context.drawText(
                    textRenderer,
                    buttonText,
                    buttonX + 10,
                    buttonY + 7,
                    if (canTrack) 0xFFDDDDDD.toInt() else 0xFF777777.toInt(),
                    false
                )
            }
        }

        super.render(context, mouseX, mouseY, delta)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, amount: Double): Boolean {
        scrollOffset = (scrollOffset - amount.toInt() * 20).coerceIn(0, maxScroll)
        return true
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button != 0) return false

        val width = this.width
        val height = this.height
        val panelWidth = 720
        val panelHeight = 420
        val panelX = (width - panelWidth) / 2
        val panelY = (height - panelHeight) / 2

        val listX = panelX + 20
        val listY = panelY + 40
        val listWidth = 300
        val listHeight = panelHeight - 60
        val rowHeight = 32

        if (mouseX in listX.toDouble()..(listX + listWidth).toDouble() &&
            mouseY in listY.toDouble()..(listY + listHeight).toDouble()) {
            val index = ((mouseY - listY + scrollOffset) / rowHeight).toInt()
            val quests = ClientQuestState.getAll().sortedBy { it.questId }
            val selected = quests.getOrNull(index)
            if (selected != null) {
                selectedQuestId = selected.questId
                return true
            }
        }

        val selected = selectedQuestId?.let { ClientQuestState.get(it) } ?: return super.mouseClicked(mouseX, mouseY, button)
        val detailX = panelX + 340
        val detailY = panelY + 40
        val detailWidth = panelWidth - 360
        val detailHeight = panelHeight - 60
        val canTrack = selected.status != QuestStatus.COMPLETED
        if (canTrack) {
            val tracked = ClientQuestState.getTrackedQuest()?.questId == selected.questId
            val buttonText = if (tracked) "Не отслеживать" else "Отслеживать"
            val buttonW = textRenderer.getWidth(buttonText) + 20
            val buttonH = 22
            val buttonX = detailX + detailWidth - buttonW - 12
            val buttonY = detailY + detailHeight - buttonH - 12
            if (mouseX in buttonX.toDouble()..(buttonX + buttonW).toDouble() &&
                mouseY in buttonY.toDouble()..(buttonY + buttonH).toDouble()) {
                if (tracked) {
                    ClientQuestState.clearTrackedQuest()
                } else {
                    ClientQuestState.setTrackedQuest(selected.questId)
                }
                return true
            }
        }

        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun shouldPause(): Boolean = false

    private fun wrapText(text: String, maxWidth: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""
        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (textRenderer.getWidth(testLine) > maxWidth) {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine)
                }
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }
        return lines
    }
}
