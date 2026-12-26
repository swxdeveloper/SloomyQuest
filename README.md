# SloomyQuest

Плагин индивидуальных квестов для Paper 1.21.4 с валютой SloomyFarm и магазином.

## Что делает

- У каждого игрока свой набор квестов (по умолчанию 4), обновляющийся раз в N часов (`refresh-hours`, по умолчанию 12).
- Типы квестов: `KILL_MOB`, `BREAK_BLOCK`, `COLLECT_ITEM`, `KILL_PLAYER` — все квесты, награды и иконки задаются в `config.yml`.
- Награда за выполненный квест — внутренняя валюта **SloomyFarm**.
- Магазин на SloomyFarm: покупка предметов из секции `shop` за валюту.
- Меню квестов (`/quest`, `/quests`) и магазина (`/quest shop`) — существуют настраиваемые слоты, иконки и заполнители.
- Админ-команды `/questadmin give <игрок> <кол-во>`, `/questadmin reset`, `/questadmin reload`.
- Опционально: общий прогресс внутри альянсов (`alliances-enabled`) и интеграция с PlaceholderAPI (`placeholderapi`).
- Сохранение данных игроков — `DataManager` (файл playerdata).

## Структура проекта

```
SloomyQuest/
├── pom.xml
├── README.md
└── src/main/
    ├── java/ru/sloomy/quest/
    │   ├── SloomyQuest.java           (главный класс)
    │   ├── command/                   (/quest, /questadmin)
    │   ├── listener/                  (PlayerListener, QuestListener)
    │   ├── manager/                   (DataManager, MenuManager, QuestManager)
    │   ├── model/                     (ActiveQuest, PlayerData, QuestDefinition,
    │   │                               QuestType, ShopItem)
    │   └── util/                      (MessageUtil, Placeholders)
    └── resources/
        ├── plugin.yml
        └── config.yml
```

## Сборка

Нужны: JDK 21+ и Maven.

```bash
mvn clean package
```

Готовый плагин: `target/SloomyQuest.jar` — киньте в папку `plugins/` сервера.

## Настройка

Все параметры — в `plugins/SloomyQuest/config.yml`:

- `refresh-hours` — период обновления квестов в часах (по умолчанию 12); `quest-count` — сколько квестов у игрока (по умолчанию 4).
- `alliances-enabled` — общий прогресс внутри альянса; `placeholderapi` — подключить PlaceholderAPI.
- `quests` — список возможных квестов (`type`, `target`, `amount`, `reward`, `icon`, `name`, `description`).
- `shop` — товары магазина (`slot`, `material`, `amount`, `price`, `name`, `lore`).
- `quest-menu` / `shop-menu` — оформление меню (таймер, слоты, иконки, заполнитель).
- `messages.*` — все тексты в стиле `&`-цветов.

## Команды

| Команда | Описание |
|---------|----------|
| `/quest` / `/quests` | Меню квестов |
| `/quest shop` | Магазин SloomyFarm |
| `/questadmin give <игрок> <кол-во>` | Выдать валюту |
| `/questadmin reset` | Обновить квесты всем |
| `/questadmin reload` | Перечитать конфиг |

## Права

- `sloomyquest.use` — меню (default: true)
- `sloomyquest.admin` — админ-команды (default: op)

## PlaceholderAPI

- `%sloomyquest_currency%` / `%sloomyquest_balance%` / `%sloomyquest_farm%`
- `%sloomyquest_quests_left%` — время до обновления
- `%sloomyquest_completed_count%` — сколько квестов выполнено
