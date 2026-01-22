package com.sh20fk.triadamira.quest

object QuestRegistry {
    private val definitions = mutableMapOf<String, QuestDefinition>()

    fun register(definition: QuestDefinition) {
        definitions[definition.id] = definition
    }

    fun get(id: String): QuestDefinition? = definitions[id]

    fun getAll(): List<QuestDefinition> = definitions.values.toList()

    fun registerDefaults() {
        if (definitions.isNotEmpty()) return

        register(
            QuestDefinition(
                id = "elza_wheat",
                title = "Пшеница для Эльзы",
                giver = "Эльза",
                description = "Эльза просит принести ей 5 пшеницы.",
                objectives = listOf(
                    QuestObjectiveDefinition(
                        id = "deliver_wheat",
                        description = "Передать 5 пшеницы Эльзе",
                        target = 5,
                        itemId = "minecraft:wheat",
                        trackInventory = true,
                        completeOnInventory = false
                    )
                )
            )
        )
    }
}
