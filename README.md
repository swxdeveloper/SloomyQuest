# SloomyQuest

Плагин индивидуальных квестов для Paper 1.21.4.

У каждого игрока свой набор квестов. Обновление раз в N часов (по умолчанию 12).

## Сборка

```bash
mvn clean package
```

Jar: `target/SloomyQuest.jar`

## Команды

| Команда | Описание |
|---------|----------|
| `/quest` / `/quests` | Меню квестов |
| `/quest shop` | Магазин SloomyFarm |
| `/questadmin give <игрок> <кол-во>` | Выдать валюту |
| `/questadmin reset` | Обновить квесты всем |
| `/questadmin reload` | Перезагрузить конфиг |

## Права

- `sloomyquest.use` — меню (default: true)
- `sloomyquest.admin` — админ-команды (default: op)

## PlaceholderAPI

- `%sloomyquest_currency%` / `%sloomyquest_balance%` / `%sloomyquest_farm%`
- `%sloomyquest_quests_left%` — время до обновления
- `%sloomyquest_completed_count%` — сколько квестов выполнено
