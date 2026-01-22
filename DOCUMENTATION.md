# TriadaMira — документация проекта

## 1. Обзор
TriadaMira — сюжетный мод для Minecraft 1.20.1 (Fabric + Kotlin) с системой диалогов, NPC на GeckoLib, квестами, UI и сетевой синхронизацией. Дополнительно есть репутация (NPC + фракции) и отдельное меню репутации.

Ключевые фичи:
- Диалоги с выбором и требованиями.
- NPC с анимациями (GeckoLib) и кастомными скинами.
- Система квестов с прогрессом, уведомлениями и сохранением.
- HUD/интерфейс диалогов и журнал квестов.
- Репутация по NPC и фракциям + отдельное меню.
- Блокировка управления и камеры при диалоге через миксины.
- Команды для теста NPC, предметов, анимаций и квестов.

## 2. Быстрый запуск
Требования:
- JDK 17
- Gradle 8.5+
- Minecraft 1.20.1
- Fabric Loader

Сборка:
```bash
./gradlew build
```

## 3. Структура проекта (основные папки)
- `src/main/kotlin/com/sh20fk/triadamira` — код мода.
- `src/main/java/com/sh20fk/triadamira/mixin` — миксины для клиента.
- `src/main/resources` — `fabric.mod.json`, миксины, ассеты, языки.

## 4. Точки входа
### Mod initializer
- `src/main/kotlin/com/sh20fk/triadamira/TriadaMiraMod.kt`
  - Регистрация предметов, NPC, команд, сетевых обработчиков, квестов и репутации.

### Client initializer
- `src/main/kotlin/com/sh20fk/triadamira/client/TriadaMiraClient.kt`
  - Регистрация рендереров, HUD, клавиш, клиентских сетевых хэндлеров.

## 5. Диалоги
### Модели
- `src/main/kotlin/com/sh20fk/triadamira/engine/DialogueModels.kt`
  - `Dialogue` — текст + список `DialogueChoice`.
  - `DialogueChoice` — текст, требование, действие, переход.
  - `ChoiceRequirement` — условия (предметы, инфо, квесты, репутация).
  - `serverActionId` — ID серверного действия (используется для квестов/репутации).

### Камера и UI
- `src/main/kotlin/com/sh20fk/triadamira/client/camera/DialogueCamera.kt`
  - Поворот камеры, разблокировка курсора, сброс инпута.
- `src/main/kotlin/com/sh20fk/triadamira/client/hud/DialogueHudRenderer.kt`
  - Рендер диалогового UI, выборов и обработка кликов.
- `src/main/kotlin/com/sh20fk/triadamira/client/input/DialogueInputHandler.kt`
  - Клики по диалогам (движение блокируется миксинами).
- `src/main/kotlin/com/sh20fk/triadamira/client/DialogueRenderState.kt`
  - Флаг диалога для скрытия HUD/прицела.

### Диалоги -> сервер
- `src/main/kotlin/com/sh20fk/triadamira/network/DialogueActionNetworking.kt`
  - Обработка `serverActionId` (например, выдача/сдача квеста, репутация).

## 6. NPC и анимации (GeckoLib)
### Базовый NPC
- `src/main/kotlin/com/sh20fk/triadamira/npc/StoryNPC.kt`
  - DataTracker: `skinName`, `BODY_ANIM`, `FACE_ANIM`.
  - Контроллеры GeckoLib: тело (движения), лицо (эмоции).

### Анимации
- `src/main/kotlin/com/sh20fk/triadamira/npc/AnimationKeys.kt`
  - Ключи анимаций для тела/эмоций.

### Конкретные NPC
- `ElzaNPC`, `MarcusNPC`, `KainNPC`, `GasterNPC`.
- Каждый задаёт диалоги и может быть связан с квестами.

### Модели/рендереры
- `StoryNPCModel.kt` — общая гео‑модель + текстуры по `skinName`.
- `npc/client/*Model.kt` и `*Renderer.kt` — индивидуальные модели/рендеры.

### Ассеты
- Модель: `assets/triadamira/geo/npc_model.geo.json`
- Анимации: `assets/triadamira/animations/npc_animations.json`
- Текстуры: `assets/triadamira/textures/entity/*.png`

## 7. Квесты
### Определения
- `QuestDefinition`, `QuestObjectiveDefinition`.
- Поддержка целей:
  - Инвентарь (`trackInventory`),
  - События мира (`eventType`, `eventTargetId`).

### Состояние и прогресс
- `QuestState`, `QuestObjectiveState`, `QuestStatus`.
- `QuestManager`:
  - Выдача, прогресс, автозавершение.
  - События мира: убийство сущностей, вход в биом.
  - Сохранение в мире (PersistentState).

### Сохранение
- `QuestSaveData.kt`
  - Сохраняет прогресс в `world/data/triadamira_quests.dat`.

### UI
- `QuestScreen` — журнал квестов, скролл, кнопка отслеживания.
- `QuestHudRenderer` — компактный HUD отслеживаемого квеста.
- `QuestNotificationManager` — уведомления справа.

### Сетевка
- `QuestNetworking` — синхронизация квестов/уведомлений.
- `QuestActionNetworking` — триггеры (например, открытие журнала).

## 8. Репутация
### Серверная часть
- `reputation/ReputationManager.kt`
- `reputation/ReputationSaveData.kt`
- `reputation/ReputationReactions.kt`

### Клиентская часть
- `client/reputation/ClientReputationState.kt`
- `client/reputation/ReputationScreen.kt`
- `network/ReputationNetworking.kt`

## 9. Команды
- `src/main/kotlin/com/sh20fk/triadamira/commands/TriadaCommands.kt`
  - `/triada summon <npc>`
  - `/triada give <item> [count]`
  - `/triada anim <animation>` — тест анимации Эльзы
  - `/triada quest give <questId>`
  - `/triada quest add <questId> <objectiveId> <amount>`

## 10. Предметы
- `ItemRegistry`, `KPKItem`, `TriadaKeyItem`.
- Модели предметов ожидаются в `assets/triadamira/models/item/*.json`.

## 11. Миксины
Файлы в `src/main/java/com/sh20fk/triadamira/mixin`:
- `InGameHudMixin` — скрывает HUD/прицел при диалоге.
- `ClientPlayerEntityMixin` — блок движения.
- `ClientPlayerInteractionManagerMixin` — блок атак.
- `KeyboardMixin` — блок клавиш, ESC закрывает диалог.
- `MouseMixin` — блок поворота камеры.
- `MouseHandlerMixin` — не даёт авто‑захват курсора.
- `InputResetMixin` — сбрасывает инпут.
- `FovMixin` — фикс FOV при диалоге.
- `ItemStackMixin` — меняет подпись ID на `StoryMod` для предметов мода.

## 12. Локализация
- `assets/triadamira/lang/ru_ru.json`
- `assets/triadamira/lang/en_us.json`

## 13. Как добавить новый NPC
1. Создай класс NPC (например `MyNpc.kt`) на базе `StoryNPC`.
2. Задай `skinName` и `customName`.
3. Добавь диалоги в `getCurrentDialogue()`.
4. Зарегистрируй NPC в `NPCManager`.
5. Добавь рендерер в `TriadaMiraClient.kt`.
6. Добавь текстуру `assets/triadamira/textures/entity/my_npc.png`.

## 14. Как добавить новый квест
1. Опиши квест в `QuestRegistry.registerDefaults()` (или отдельном реестре).
2. Для инвентаря: `trackInventory=true`, `itemId`.
3. Для событий мира: `eventType` и `eventTargetId`.
4. Для ручного триггера — вызывай `QuestManager.updateObjective()`.

## 15. Где править UI
- Цвета и стили: `client/hud/DialogueColors.kt`.
- Диалоговый HUD: `DialogueHudRenderer.kt`.
- Журнал квестов: `QuestScreen.kt`.
- Мини‑HUD: `QuestHudRenderer.kt`.
- Репутация: `client/reputation/ReputationScreen.kt`.

## 16. Важные заметки
- Сохранения квестов: `world/data/triadamira_quests.dat`.
- Сохранения репутации: `world/data/triadamira_reputation.dat`.
- Гео‑модель GeckoLib должна быть версии 1.12.0.
- Для тестов используйте команды `triada` для быстрой выдачи.

---

## 17. Гайды с примерами

### 17.1 UI: быстрые правки интерфейса
Где менять цвета:
- `src/main/kotlin/com/sh20fk/triadamira/client/hud/DialogueColors.kt`

Пример замены цвета панели:
```kotlin
// DialogueColors.kt
const val PANEL_BG_NORMAL = 0xBB3A1F2E.toInt()
```

### 17.2 Диалоги: как добавить новый диалог
Минимальный пример:
```kotlin
val intro = Dialogue(
    id = "npc_intro",
    npcName = "Маркус",
    text = "Привет. Чем могу помочь?",
    choices = listOf(
        DialogueChoice(
            text = "Нужна работа",
            nextDialogue = null
        ),
        DialogueChoice(
            text = "Показать ключ",
            requirement = ChoiceRequirement.HasItem("triadamira:triada_key", 1),
            serverActionId = "give_key",
            nextDialogue = null
        )
    )
)
```

Если нужно серверное действие:
- Ставь `serverActionId` в `DialogueChoice`.
- Обработка в `DialogueActionNetworking`.

### 17.3 Квесты: как добавить новый квест
```kotlin
QuestRegistry.register(
    QuestDefinition(
        id = "my_quest",
        title = "Найти ключ",
        giver = "Эльза",
        description = "Нужен ключ от старого склада.",
        objectives = listOf(
            QuestObjectiveDefinition(
                id = "find_key",
                description = "Найти ключ",
                target = 1
            )
        )
    )
)
```

Квест на инвентарь:
```kotlin
QuestObjectiveDefinition(
    id = "collect_wheat",
    description = "Собрать 5 пшеницы",
    target = 5,
    itemId = "minecraft:wheat",
    trackInventory = true,
    completeOnInventory = true
)
```

Квест на событие мира (убийство/биом):
```kotlin
QuestObjectiveDefinition(
    id = "kill_zombie",
    description = "Уничтожить 3 зомби",
    target = 3,
    eventType = QuestEventType.KILL_ENTITY,
    eventTargetId = "minecraft:zombie"
)
```

Чтобы вручную обновить прогресс:
```kotlin
QuestManager.updateObjective(player, "my_quest", "find_key", 1)
```

---
Если нужно — добавлю отдельный гайд по анимациям GeckoLib и ассетам.
