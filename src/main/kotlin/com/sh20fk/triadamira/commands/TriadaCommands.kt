package com.sh20fk.triadamira.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.sh20fk.triadamira.engine.NPCManager
import com.sh20fk.triadamira.npc.ElzaNPC
import com.sh20fk.triadamira.quest.QuestManager
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.registry.Registries
import net.minecraft.server.command.CommandManager.argument
import net.minecraft.server.command.CommandManager.literal
import net.minecraft.server.command.ServerCommandSource
import net.minecraft.text.Text
import net.minecraft.util.Identifier

object TriadaCommands {
    fun register() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            dispatcher.register(
                literal("triada")
                    .then(
                        literal("summon").then(
                            argument("npc", StringArgumentType.word()).executes { context ->
                                summonNpc(context)
                            }
                        )
                    )
                    .then(
                        literal("give").then(
                            argument("item", StringArgumentType.word()).executes { context ->
                                giveItem(context, 1)
                            }.then(
                                argument("count", IntegerArgumentType.integer(1, 64)).executes { context ->
                                    val count = IntegerArgumentType.getInteger(context, "count")
                                    giveItem(context, count)
                                }
                            )
                        )
                    )
                    .then(
                        literal("anim").then(
                            argument("animation", StringArgumentType.word()).executes { context ->
                                playElzaAnimation(context)
                            }
                        )
                    )
                    .then(
                        literal("quest")
                            .then(
                                literal("give").then(
                                    argument("questId", StringArgumentType.word()).executes { context ->
                                        giveQuest(context)
                                    }
                                )
                            )
                            .then(
                                literal("add").then(
                                    argument("questId", StringArgumentType.word()).then(
                                        argument("objectiveId", StringArgumentType.word()).then(
                                            argument("amount", IntegerArgumentType.integer(1, 999)).executes { context ->
                                                addQuestProgress(context)
                                            }
                                        )
                                    )
                                )
                            )
                    )
            )
        }
    }

    private fun giveItem(context: CommandContext<ServerCommandSource>, count: Int): Int {
        val player = context.source.player ?: return 0
        val itemName = StringArgumentType.getString(context, "item")

        val resolvedId = when (itemName) {
            "kpk", "kpk_device" -> Identifier("triadamira", "kpk_device")
            "key", "triada_key" -> Identifier("triadamira", "triada_key")
            else -> Identifier("triadamira", itemName)
        }

        val item = Registries.ITEM.get(resolvedId)
        if (item == Items.AIR) {
            player.sendMessage(Text.literal("Неизвестный предмет: $itemName"), false)
            return 0
        }

        player.giveItemStack(ItemStack(item, count))
        player.sendMessage(Text.literal("Выдан предмет $itemName x$count"), false)
        return 1
    }

    private fun summonNpc(context: CommandContext<ServerCommandSource>): Int {
        val player = context.source.player ?: return 0
        val name = StringArgumentType.getString(context, "npc").lowercase()
        val type = NPCManager.getNpcType(name)
        if (type == null) {
            player.sendMessage(Text.literal("Неизвестный NPC: $name"), false)
            return 0
        }
        val entity = type.create(player.world) ?: return 0
        entity.refreshPositionAndAngles(player.x, player.y, player.z, player.yaw, player.pitch)
        player.world.spawnEntity(entity)
        player.sendMessage(Text.literal("NPC $name создан."), false)
        return 1
    }

    private fun playElzaAnimation(context: CommandContext<ServerCommandSource>): Int {
        val player = context.source.player ?: return 0
        val animName = StringArgumentType.getString(context, "animation")
        val world = player.world
        val elza = world.getEntitiesByClass(
            ElzaNPC::class.java,
            player.boundingBox.expand(10.0)
        ) { true }.firstOrNull()

        if (elza == null) {
            player.sendMessage(Text.literal("Эльза не найдена рядом."), false)
            return 0
        }

        if (animName == "clear" || animName == "reset") {
            elza.resetAnims()
            player.sendMessage(Text.literal("Анимация Эльзы сброшена."), false)
        } else {
            elza.setBodyAnim(animName)
            player.sendMessage(Text.literal("Эльза играет: $animName"), false)
        }
        return 1
    }

    private fun giveQuest(context: CommandContext<ServerCommandSource>): Int {
        val player = context.source.player ?: return 0
        val questId = StringArgumentType.getString(context, "questId")
        QuestManager.giveQuest(player, questId)
        player.sendMessage(Text.literal("Квест выдан: $questId"), false)
        return 1
    }

    private fun addQuestProgress(context: CommandContext<ServerCommandSource>): Int {
        val player = context.source.player ?: return 0
        val questId = StringArgumentType.getString(context, "questId")
        val objectiveId = StringArgumentType.getString(context, "objectiveId")
        val amount = IntegerArgumentType.getInteger(context, "amount")
        QuestManager.updateObjective(player, questId, objectiveId, amount)
        player.sendMessage(Text.literal("Прогресс обновлен: $questId/$objectiveId +$amount"), false)
        return 1
    }

}
