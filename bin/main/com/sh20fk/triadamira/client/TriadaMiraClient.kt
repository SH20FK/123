package com.sh20fk.triadamira.client

import com.sh20fk.triadamira.client.camera.DialogueCamera
import com.sh20fk.triadamira.client.hud.DialogueHudRenderer
import com.sh20fk.triadamira.client.input.DialogueInputHandler
import com.sh20fk.triadamira.client.quest.QuestHudRenderer
import com.sh20fk.triadamira.client.quest.QuestNotificationManager
import com.sh20fk.triadamira.client.quest.QuestScreen
import com.sh20fk.triadamira.client.reputation.ReputationScreen
import com.sh20fk.triadamira.network.QuestActionNetworking
import com.sh20fk.triadamira.network.QuestNetworking
import com.sh20fk.triadamira.network.ReputationNetworking
import com.sh20fk.triadamira.npc.ElzaNPC
import com.sh20fk.triadamira.npc.GasterNPC
import com.sh20fk.triadamira.npc.KainNPC
import com.sh20fk.triadamira.npc.MarcusNPC
import com.sh20fk.triadamira.npc.client.ElzaRenderer
import com.sh20fk.triadamira.npc.client.GasterRenderer
import com.sh20fk.triadamira.npc.client.KainRenderer
import com.sh20fk.triadamira.npc.client.MarcusRenderer
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import org.lwjgl.glfw.GLFW

class TriadaMiraClient : ClientModInitializer {
    override fun onInitializeClient() {
        println("[TriadaMira Client] Client init...")

        QuestNetworking.registerClient()
        ReputationNetworking.registerClient()

        EntityRendererRegistry.register(ElzaNPC.ENTITY_TYPE) { context ->
            ElzaRenderer(context)
        }
        EntityRendererRegistry.register(MarcusNPC.ENTITY_TYPE) { context ->
            MarcusRenderer(context)
        }
        EntityRendererRegistry.register(KainNPC.ENTITY_TYPE) { context ->
            KainRenderer(context)
        }
        EntityRendererRegistry.register(GasterNPC.ENTITY_TYPE) { context ->
            GasterRenderer(context)
        }

        HudRenderCallback.EVENT.register { context, tickDelta ->
            DialogueRenderState.isInDialogue = DialogueHudRenderer.isActive()
            if (DialogueHudRenderer.isActive()) {
                DialogueHudRenderer.render(context, tickDelta)
            }
            QuestNotificationManager.render(context)
            QuestHudRenderer.render(context)
        }
        val questKey = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "key.triadamira.open_quests",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "key.categories.triadamira"
            )
        )
        val reputationKey = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "key.triadamira.open_reputation",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.triadamira"
            )
        )

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            DialogueCamera.tick()
            QuestNotificationManager.tick()
            QuestHudRenderer.tick()
            while (questKey.wasPressed()) {
                if (!DialogueHudRenderer.isActive()) {
                    QuestNetworking.requestSync()
                    client.setScreen(QuestScreen())
                    QuestActionNetworking.send("quest_menu_open")
                }
            }
            while (reputationKey.wasPressed()) {
                if (!DialogueHudRenderer.isActive()) {
                    client.setScreen(ReputationScreen())
                }
            }
        }

        DialogueInputHandler.register()

        println("[TriadaMira Client] Client initialized.")
    }
}
