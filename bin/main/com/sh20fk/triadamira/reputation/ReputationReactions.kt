package com.sh20fk.triadamira.reputation

data class ReactionAction(val npcId: String, val reaction: ReputationReaction)

object ReputationReactions {
    private val data: Map<String, Map<ReputationChoice, ReputationReaction>> = mapOf(
        "renate" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Смягчается, расслабляет плечи, дыхание ровнее.",
                line = "Спасибо. Я не одна.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.OBSERVERS to 1)
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Смотрит в сторону, короткая пауза.",
                line = "Ладно. Справлюсь сама.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Сжимает кулаки, голос холоднее.",
                line = "Тогда не мешай.",
                npcDelta = -2,
                factionDelta = mapOf(ReputationFaction.RIFT to 1)
            )
        ),
        "elza" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Слегка улыбается, жестом приглашает ближе.",
                line = "Ты умеешь слушать. Скажу больше.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.OBSERVERS to 1),
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Вздыхает, взгляд вниз.",
                line = "Я пойму, если тебе всё равно.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Отворачивается, руки на прилавке.",
                line = "Тогда разговор окончен.",
                npcDelta = -2
            )
        ),
        "marcus" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Хлопает по плечу, улыбается.",
                line = "Знал, что ты нормальная.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.OBSERVERS to 1),
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Короткий кивок без эмоций.",
                line = "Понял. Держись.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Напрягается, голос жёстче.",
                line = "С тобой трудно говорить.",
                npcDelta = -2
            )
        ),
        "kain" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Глаза горят, жест открытый.",
                line = "Триада тебя слышит.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.RIFT to 2),
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Хмурится, делает шаг назад.",
                line = "Сомнение — слабость.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Напряжён, голос холодный.",
                line = "Ты мешаешь пути.",
                npcDelta = -3,
                factionDelta = mapOf(ReputationFaction.RIFT to -1)
            )
        ),
        "gray" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Короткий одобрительный кивок.",
                line = "Разумный выбор.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.SYNDICATE to 2),
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Холодный взгляд, пауза.",
                line = "Ты не определилась.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Шаг вперёд, голос стальной.",
                line = "Ты становишься проблемой.",
                npcDelta = -3,
                factionDelta = mapOf(ReputationFaction.SYNDICATE to -2)
            )
        ),
        "rina" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Облегчённый вдох, руки перестают дрожать.",
                line = "Спасибо… я попробую всё исправить.",
                npcDelta = 2,
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Пожимает плечами, взгляд уходит.",
                line = "Ладно. Я всё равно попробую.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Отстраняется, голос срывается.",
                line = "Ты не понимаешь… хватит.",
                npcDelta = -2
            )
        ),
        "nora" to mapOf(
            ReputationChoice.EMPATHY to ReputationReaction(
                visual = "Тёплый взгляд, мягкая улыбка.",
                line = "Ты хороший человек.",
                npcDelta = 2,
                factionDelta = mapOf(ReputationFaction.OBSERVERS to 1),
            ),
            ReputationChoice.APATHY to ReputationReaction(
                visual = "Деловой тон, без эмоций.",
                line = "Если поможешь — хорошо. Если нет — справлюсь.",
                npcDelta = 0
            ),
            ReputationChoice.AGGRESSION to ReputationReaction(
                visual = "Строгий взгляд, шаг в сторону.",
                line = "Тогда не стой на пути.",
                npcDelta = -2
            )
        )
    )

    private val actionAliases: Map<String, Pair<String, ReputationChoice>> = mapOf(
        "elza_story_meet" to ("elza" to ReputationChoice.EMPATHY),
        "elza_story_advice" to ("elza" to ReputationChoice.APATHY),
        "elza_story_triada" to ("elza" to ReputationChoice.AGGRESSION),

        "marcus_story_meet" to ("marcus" to ReputationChoice.EMPATHY),
        "marcus_story_warning" to ("marcus" to ReputationChoice.APATHY),
        "marcus_story_factory" to ("marcus" to ReputationChoice.AGGRESSION),

        "kain_story_listen" to ("kain" to ReputationChoice.EMPATHY),
        "kain_story_doubt" to ("kain" to ReputationChoice.APATHY),
        "kain_story_trial" to ("kain" to ReputationChoice.AGGRESSION),

        "gray_story_accept" to ("gray" to ReputationChoice.EMPATHY),
        "gray_story_warning" to ("gray" to ReputationChoice.APATHY),
        "gray_story_reject" to ("gray" to ReputationChoice.AGGRESSION),

        "rina_story_meet" to ("rina" to ReputationChoice.EMPATHY),
        "rina_story_channel_start" to ("rina" to ReputationChoice.APATHY),
        "rina_story_blame" to ("rina" to ReputationChoice.AGGRESSION),

        "nora_story_patients" to ("nora" to ReputationChoice.EMPATHY),
        "nora_story_info" to ("nora" to ReputationChoice.APATHY),
        "nora_story_supplies_start" to ("nora" to ReputationChoice.AGGRESSION),

        "renate_story_resonance" to ("renate" to ReputationChoice.EMPATHY),
        "renate_story_ignore" to ("renate" to ReputationChoice.APATHY),
        "renate_story_choice" to ("renate" to ReputationChoice.AGGRESSION)
    )

    val actionMap: Map<String, ReactionAction> = buildMap {
        data.forEach { (npcId, choices) ->
            choices.forEach { (choice, reaction) ->
                put(actionId(npcId, choice), ReactionAction(npcId, reaction))
            }
        }
        actionAliases.forEach { (actionId, pair) ->
            val (npcId, choice) = pair
            val reaction = get(npcId, choice) ?: return@forEach
            put(actionId, ReactionAction(npcId, reaction))
        }
    }

    fun actionId(npcId: String, choice: ReputationChoice): String {
        return "rep_${npcId}_${choice.id}"
    }

    fun get(npcId: String, choice: ReputationChoice): ReputationReaction? {
        return data[npcId]?.get(choice)
    }

    fun getByAction(actionId: String): ReactionAction? {
        return actionMap[actionId]
    }
}
