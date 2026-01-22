package com.sh20fk.triadamira

import com.sh20fk.triadamira.commands.TriadaCommands
import com.sh20fk.triadamira.engine.NPCManager
import com.sh20fk.triadamira.items.ItemRegistry
import com.sh20fk.triadamira.network.DialogueActionNetworking
import com.sh20fk.triadamira.network.DialogueNpcFreezeNetworking
import com.sh20fk.triadamira.network.QuestActionNetworking
import com.sh20fk.triadamira.network.QuestNetworking
import com.sh20fk.triadamira.quest.QuestManager
import com.sh20fk.triadamira.quest.QuestRegistry
import com.sh20fk.triadamira.reputation.ReputationManager
import net.fabricmc.api.ModInitializer

object TriadaMiraMod : ModInitializer {
    const val MOD_ID = "triadamira"

    override fun onInitialize() {
        println("[TriadaMira] Mod initialization...")

        ItemRegistry.register()
        NPCManager.register()
        TriadaCommands.register()
        DialogueActionNetworking.registerServer()
        DialogueNpcFreezeNetworking.registerServer()
        QuestActionNetworking.registerServer()
        QuestNetworking.registerServer()
        QuestRegistry.registerDefaults()
        QuestManager.registerServer()
        ReputationManager.registerServer()

        println("[TriadaMira] Mod initialized!")
    }
}
