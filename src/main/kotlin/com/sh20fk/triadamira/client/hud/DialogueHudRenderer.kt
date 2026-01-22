package com.sh20fk.triadamira.client.hud

import com.sh20fk.triadamira.client.camera.DialogueCamera
import com.sh20fk.triadamira.engine.Dialogue
import com.sh20fk.triadamira.engine.DialogueChoice
import com.sh20fk.triadamira.engine.isUnlocked
import com.sh20fk.triadamira.network.DialogueActionNetworking
import net.minecraft.client.MinecraftClient
import net.minecraft.client.font.TextRenderer
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.network.ClientPlayerEntity
import net.minecraft.client.network.OtherClientPlayerEntity
import net.minecraft.client.world.ClientWorld
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.sound.SoundEvent
import net.minecraft.sound.SoundEvents
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.util.math.RotationAxis
import java.lang.reflect.Method
import java.util.UUID
import kotlin.math.sin

object DialogueHudRenderer {

    private var currentDialogue: Dialogue? = null
    private var hoveredChoice = -1

    // Animation
    private var animationProgress = 0f
    private var pulseTimer = 0f

    private const val UI_SCALE = 0.65f

    // Sizes
    private const val CHOICE_PANEL_WIDTH = 230
    private const val CHOICE_PANEL_HEIGHT = 36
    private const val CHOICE_SPACING = 6
    private const val BOTTOM_PANEL_HEIGHT = 90
    private const val AVATAR_SIZE = 82
    private const val NAME_TAG_WIDTH = 120
    private const val NAME_TAG_HEIGHT = 28

    // Cache wrapped dialogue text to avoid per-frame allocations.
    private var cachedDialogueId: String? = null
    private var cachedDialogueText = ""
    private var cachedTextWidth = -1
    private var cachedWrappedText: List<String> = emptyList()

    // Cache a fake player instance to avoid per-frame allocations.
    private var cachedFakePlayer: OtherClientPlayerEntity? = null
    private var cachedFakePlayerWorld: ClientWorld? = null
    private var cachedFakePlayerUuid: UUID? = null
    private var cachedFakePlayerModel: String? = null
    private var cachedSetModelMethod: Method? = null

    fun showDialogue(dialogue: Dialogue) {
        currentDialogue = dialogue
        hoveredChoice = -1
        animationProgress = 0f
        pulseTimer = 0f
        cachedDialogueId = null
        cachedDialogueText = ""
        cachedTextWidth = -1
        cachedWrappedText = emptyList()
    }

    fun hideDialogue() {
        currentDialogue = null
        hoveredChoice = -1
    }

    fun close() {
        currentDialogue = null
        hoveredChoice = -1
        com.sh20fk.triadamira.client.DialogueRenderState.isInDialogue = false
        DialogueCamera.endDialogue()
        println("[DialogueHudRenderer] Dialogue closed")
    }

    fun closeDialogue() {
        close()
    }

    fun isActive() = currentDialogue != null

    fun render(context: DrawContext, tickDelta: Float) {
        val dialogue = currentDialogue ?: return
        val width = context.scaledWindowWidth
        val height = context.scaledWindowHeight

        // Update animation
        if (animationProgress < 1f) {
            animationProgress += 0.05f
        }
        pulseTimer += tickDelta * 0.05f

        val scaledWidth = (width / UI_SCALE).toInt()
        val scaledHeight = (height / UI_SCALE).toInt()

        context.fill(0, 0, width, height, DialogueColors.OVERLAY)

        context.matrices.push()
        context.matrices.scale(UI_SCALE, UI_SCALE, 1f)
        renderChoicePanels(context, dialogue, scaledWidth, scaledHeight)
        renderBottomPanel(context, dialogue, scaledWidth, scaledHeight, tickDelta)
        context.matrices.pop()
    }

    // ========== CHOICE PANELS ==========
    private fun renderChoicePanels(context: DrawContext, dialogue: Dialogue, width: Int, height: Int) {
        val client = MinecraftClient.getInstance()
        val startX = 12
        val startY = 12

        // Mouse position
        val mouseX = (client.mouse.x * width / client.window.width).toInt()
        val mouseY = (client.mouse.y * height / client.window.height).toInt()

        hoveredChoice = -1

        dialogue.choices.forEachIndexed { index, choice ->
            val y = startY + index * (CHOICE_PANEL_HEIGHT + CHOICE_SPACING)

            // Slide-in animation from left
            val slideOffset = ((-CHOICE_PANEL_WIDTH) * (1f - easeOut(animationProgress))).toInt()
            val panelX = startX + slideOffset

            // Checks
            val isLocked = !choice.isUnlocked(client.player!!)
            val isHovered = mouseX in panelX..(panelX + CHOICE_PANEL_WIDTH) &&
                mouseY in y..(y + CHOICE_PANEL_HEIGHT)

            if (isHovered) hoveredChoice = index

            // Background color
            val bgColor = when {
                isLocked -> DialogueColors.PANEL_BG_LOCKED
                isHovered -> DialogueColors.PANEL_BG_HOVER
                else -> DialogueColors.PANEL_BG_NORMAL
            }

            // Panel
            context.fill(
                panelX, y,
                panelX + CHOICE_PANEL_WIDTH, y + CHOICE_PANEL_HEIGHT,
                bgColor
            )

            // Border
            val borderColor = if (isHovered && !isLocked) {
                DialogueColors.BORDER_HOVER
            } else {
                DialogueColors.BORDER_NORMAL
            }
            drawThickBorder(context, panelX, y, CHOICE_PANEL_WIDTH, CHOICE_PANEL_HEIGHT, borderColor, 2)

            // Inner glow on hover
            if (isHovered && !isLocked) {
                val pulse = (sin(pulseTimer.toDouble()) * 0.2 + 0.3).toFloat()
                val glowAlpha = (0x33 * pulse).toInt()
                val glowColor = (glowAlpha shl 24) or 0xFF4D6D

                context.fill(
                    panelX + 3, y + 3,
                    panelX + CHOICE_PANEL_WIDTH - 3, y + CHOICE_PANEL_HEIGHT - 3,
                    glowColor
                )
            }

            // Left icon
            val icon = if (isLocked) "X" else ">"
            val iconColor = if (isLocked) DialogueColors.ICON_LOCK else DialogueColors.ICON_ARROW

            context.drawText(
                client.textRenderer,
                icon,
                panelX + 10,
                y + CHOICE_PANEL_HEIGHT / 2 - 4,
                iconColor,
                false
            )

            // Choice text
            val text = if (isLocked) "???" else choice.text
            val textColor = when {
                isLocked -> DialogueColors.TEXT_LOCKED
                isHovered -> DialogueColors.TEXT_HOVER
                else -> DialogueColors.TEXT_NORMAL
            }

            // Truncate if too long
            val maxTextWidth = CHOICE_PANEL_WIDTH - 70
            val displayText = truncateText(text, maxTextWidth, client.textRenderer)

            context.drawText(
                client.textRenderer,
                displayText,
                panelX + 34,
                y + CHOICE_PANEL_HEIGHT / 2 - 4,
                textColor,
                true
            )
        }
    }

    // ========== НИЖНЯЯ ПАНЕЛЬ (СТИЛЬ "ПРОРЫВ") ==========
    private fun renderBottomPanel(context: DrawContext, dialogue: Dialogue, width: Int, height: Int, delta: Float) {
        val client = MinecraftClient.getInstance()
        val panelHeight = 180
        val panelOffset = 70
        val panelY = height - panelHeight + panelOffset

        context.fill(0, panelY, width, height, DialogueColors.BOTTOM_PANEL_BG)

        val lineHeight = 4
        context.fill(0, panelY, width, panelY + lineHeight, DialogueColors.BOTTOM_PANEL_LINE)

        val avatarSize = 120
        val avatarLeft = 40
        val avatarTop = panelY - 20

        val borderThick = 6
        context.fill(
            avatarLeft - borderThick,
            avatarTop - borderThick,
            avatarLeft + avatarSize + borderThick,
            avatarTop + avatarSize + borderThick,
            0xFF000000.toInt()
        )

        drawThickBorder(
            context,
            avatarLeft,
            avatarTop,
            avatarSize,
            avatarSize,
            DialogueColors.BOTTOM_PANEL_LINE,
            borderThick
        )

        renderPlayerAvatar(context, avatarLeft, avatarTop, delta)

        val textX = avatarLeft + avatarSize + 30
        val textY = panelY + 30
        val textWidth = width - textX - 50

        context.matrices.push()
        context.matrices.translate(textX.toDouble(), textY.toDouble(), 0.0)
        context.matrices.scale(1.2f, 1.2f, 1.2f)
        context.drawText(client.textRenderer, dialogue.npcName, 0, 0, DialogueColors.TEXT_ACCENT, true)
        context.matrices.pop()

        val wrappedText = getWrappedDialogueText(dialogue, textWidth, client.textRenderer)
        wrappedText.forEachIndexed { index, line ->
            context.drawText(
                client.textRenderer,
                line,
                textX,
                textY + 25 + index * 14,
                DialogueColors.TEXT_PINK,
                true
            )
        }

        val rightBoxW = 200
        val rightBoxH = 50
        val rightBoxX = width - rightBoxW - 40
        val rightBoxY = panelY - 8
        val rightBorderThick = 4

        context.fill(
            rightBoxX - rightBorderThick,
            rightBoxY - rightBorderThick,
            rightBoxX + rightBoxW + rightBorderThick,
            rightBoxY + rightBoxH + rightBorderThick,
            0xFF000000.toInt()
        )
        drawThickBorder(context, rightBoxX, rightBoxY, rightBoxW, rightBoxH, DialogueColors.BOTTOM_PANEL_LINE, 2)

        context.drawText(client.textRenderer, "Собеседник:", rightBoxX + 10, rightBoxY + 8, 0xFFAAAAAA.toInt(), false)

        context.matrices.push()
        context.matrices.translate((rightBoxX + 10).toDouble(), (rightBoxY + 22).toDouble(), 0.0)
        context.matrices.scale(1.2f, 1.2f, 1.2f)
        context.drawText(client.textRenderer, dialogue.npcName, 0, 0, DialogueColors.TEXT_PINK, true)
        context.matrices.pop()
    }

    // ========== РЕНДЕР АВАТАРА ==========
    private fun renderPlayerAvatar(context: DrawContext, x: Int, y: Int, delta: Float) {
        val client = MinecraftClient.getInstance()
        val realPlayer = client.player ?: return
        val world = client.world ?: return

        val fakePlayer = getOrCreateFakePlayer(client, realPlayer, world)

        val headScreenX = 260
        val headScreenY = 730

        val mouseX = client.mouse.x.toDouble()
        val mouseY = client.mouse.y.toDouble()

        val diffX = mouseX - headScreenX
        val diffY = mouseY - headScreenY

        val sensitivity = 0.35

        val headYaw = -(diffX * sensitivity).coerceIn(-60.0, 60.0).toFloat()
        val headPitch = (diffY * sensitivity).coerceIn(-40.0, 40.0).toFloat()

        fakePlayer.headYaw = headYaw
        fakePlayer.pitch = headPitch
        fakePlayer.prevHeadYaw = headYaw
        fakePlayer.prevPitch = headPitch
        fakePlayer.yaw = 0f
        fakePlayer.bodyYaw = 0f

        context.matrices.push()
        context.matrices.translate((x + 60).toDouble(), (y + 110).toDouble(), 100.0)

        val scale = 50f
        context.matrices.scale(scale, scale, -scale)
        context.matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f))

        val dispatcher = client.entityRenderDispatcher
        dispatcher.setRenderShadows(false)

        val options = client.options
        val wasHudHidden = options.hudHidden
        options.hudHidden = true

        val fullBright = 15728880

        try {
            dispatcher.render(
                fakePlayer,
                0.0, 0.0, 0.0,
                0f, delta,
                context.matrices,
                client.bufferBuilders.entityVertexConsumers,
                fullBright
            )
        } finally {
            options.hudHidden = wasHudHidden
            dispatcher.setRenderShadows(true)
            context.matrices.pop()
        }
    }

    // ========== CLICK HANDLING ==========
    fun handleClick(mouseX: Double, mouseY: Double): Boolean {
        return selectChoice(hoveredChoice)
    }

    fun handleChoiceIndex(index: Int): Boolean {
        return selectChoice(index)
    }

    private fun handleChoice(choice: DialogueChoice) {
        val client = MinecraftClient.getInstance()
        val player = client.player ?: return

        if (player is ServerPlayerEntity) {
            choice.action?.invoke(player)
        }

        val actionIds = LinkedHashSet<String>()
        if (choice.serverActionId != null) {
            actionIds.add(choice.serverActionId)
        }
        actionIds.addAll(choice.serverActionIds)
        if (actionIds.isNotEmpty()) {
            val npcId = DialogueCamera.getTargetNpcId()
            if (npcId != null) {
                actionIds.forEach { actionId ->
                    DialogueActionNetworking.send(actionId, npcId)
                }
            }
        }

        if (choice.nextDialogue != null) {
            showDialogue(choice.nextDialogue)
        } else {
            close()
        }
    }

    private fun selectChoice(index: Int): Boolean {
        if (index < 0) return false
        val client = MinecraftClient.getInstance()
        client.player ?: return false
        val choice = currentDialogue?.choices?.getOrNull(index) ?: return false

        if (!choice.isUnlocked(client.player!!)) {
            client.player?.playSound(resolveSound(SoundEvents.BLOCK_CHEST_LOCKED), 1.0f, 1.0f)
            return true
        }

        client.player?.playSound(resolveSound(SoundEvents.UI_BUTTON_CLICK), 1.0f, 1.0f)

        handleChoice(choice)
        return true
    }

    // ========== UTILITIES ==========
    private fun drawThickBorder(context: DrawContext, x: Int, y: Int, width: Int, height: Int, color: Int, thickness: Int) {
        for (i in 0 until thickness) {
            context.drawBorder(x - i, y - i, width + i * 2, height + i * 2, color)
        }
    }

    private fun easeOut(t: Float): Float {
        val t1 = t - 1f
        return t1 * t1 * t1 + 1f
    }

    private fun wrapText(text: String, maxWidth: Int, textRenderer: TextRenderer): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (textRenderer.getWidth(testLine) > maxWidth) {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            } else {
                currentLine = testLine
            }
        }

        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }

    private fun truncateText(text: String, maxWidth: Int, textRenderer: TextRenderer): String {
        return if (textRenderer.getWidth(text) > maxWidth) {
            var truncated = text
            while (textRenderer.getWidth("$truncated...") > maxWidth && truncated.isNotEmpty()) {
                truncated = truncated.dropLast(1)
            }
            "$truncated..."
        } else {
            text
        }
    }

    private fun resolveSound(event: Any): SoundEvent {
        return when (event) {
            is SoundEvent -> event
            is RegistryEntry<*> -> event.value() as SoundEvent
            else -> error("Unsupported sound event type: ${event::class.java.name}")
        }
    }

    private fun getWrappedDialogueText(dialogue: Dialogue, textWidth: Int, textRenderer: TextRenderer): List<String> {
        if (dialogue.id == cachedDialogueId && dialogue.text == cachedDialogueText && textWidth == cachedTextWidth) {
            return cachedWrappedText
        }

        val wrapped = wrapText(dialogue.text, textWidth, textRenderer)
        cachedDialogueId = dialogue.id
        cachedDialogueText = dialogue.text
        cachedTextWidth = textWidth
        cachedWrappedText = wrapped
        return wrapped
    }

    private fun getOrCreateFakePlayer(
        client: MinecraftClient,
        realPlayer: ClientPlayerEntity,
        world: ClientWorld
    ): OtherClientPlayerEntity {
        val cached = cachedFakePlayer
        if (cached != null && cachedFakePlayerWorld === world && cachedFakePlayerUuid == realPlayer.uuid) {
            val model = realPlayer.model
            if (cachedFakePlayerModel != model) {
                trySetModel(cached, model)
                cachedFakePlayerModel = model
            }
            return cached
        }

        val fake = OtherClientPlayerEntity(world, realPlayer.gameProfile)
        trySetModel(fake, realPlayer.model)
        cachedFakePlayerModel = realPlayer.model
        fake.customName = net.minecraft.text.Text.empty()
        fake.isCustomNameVisible = false
        cachedFakePlayer = fake
        cachedFakePlayerWorld = world
        cachedFakePlayerUuid = realPlayer.uuid
        return fake
    }

    private fun trySetModel(fake: OtherClientPlayerEntity, model: String) {
        val method = cachedSetModelMethod ?: runCatching {
            fake.javaClass.getMethod("setModel", String::class.java)
        }.getOrNull().also { cachedSetModelMethod = it }

        try {
            method?.invoke(fake, model)
        } catch (_: Exception) {
        }
    }
}




















