package com.sh20fk.triadamira.client.input

import com.sh20fk.triadamira.client.camera.DialogueCamera
import com.sh20fk.triadamira.client.hud.DialogueHudRenderer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.MinecraftClient
import org.lwjgl.glfw.GLFW

object DialogueInputHandler {
    
    private var wasLeftClickPressed = false
    
    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            handleInput(client)
        }
    }
    
    private fun handleInput(client: MinecraftClient) {
        if (!DialogueCamera.isInDialogue()) return
        
        // Only handle clicks.
        val isLeftClickPressed = GLFW.glfwGetMouseButton(
            client.window.handle,
            GLFW.GLFW_MOUSE_BUTTON_LEFT
        ) == GLFW.GLFW_PRESS
        
        if (isLeftClickPressed && !wasLeftClickPressed) {
            val mouseX = client.mouse.x
            val mouseY = client.mouse.y
            
            val clicked = DialogueHudRenderer.handleClick(mouseX, mouseY)
            if (clicked) {
                println("[DialogueInput] Click handled")
            }
        }
        
        wasLeftClickPressed = isLeftClickPressed
    }
}
