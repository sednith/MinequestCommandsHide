# MinequestCommandsHide

Velocity-плагин, который скрывает команды от игроков по группам **LuckPerms**:
убирает их из клиентского дерева команд, из таб-комплита, запрещает выполнение
и перехватывает `/help`, показывая только реально доступные игроку команды.

Работает только через официальный Velocity API, без Protocolize и packet-хаков.
Сборка использует Velocity API 4.4.1 с поддержкой Minecraft 26.4.1.

## Возможности

- Режимы `whitelist` (видно только перечисленное) и `blacklist` (скрыто только перечисленное).
- Группы берутся из LuckPerms по имени, наследование групп учитывается.
- Группа `default` применяется всегда как базовая.
- Скрытые команды не выполняются, вместо них отправляется настраиваемый текст.
- Таб-комплит и клиентский список команд (`PlayerAvailableCommandsEvent`) фильтруются.
- `/help` (и `?`) перехватывается прокси и показывает кликабельный список только видимых команд.
- Удаление дублей `plugin:command` из дерева (`remove-plugin-prefix`).
- `/mch reload` — перечитать конфиг без перезапуска прокси.
- При битом конфиге — fail-open: сервер не блокируется, ошибка пишется в лог.
- Если LuckPerms недоступен, применяется только группа `default`.

## Права

| Право | Описание |
| --- | --- |
| `mch.bypass` или `minequestcommandshide.bypass` | Полный обход фильтрации: видно и можно всё |
| `mch.reload` или `minequestcommandshide.reload` | Доступ к `/mch reload` |

Достаточно любого из двух вариантов.

## Команды

```
/mch reload
/minequestcommandshide reload
```

## Конфиг

Файл: `plugins/minequestcommandshide/config.yml`. Создаётся при первом запуске.

```yaml
mode: whitelist          # whitelist | blacklist
remove-plugin-prefix: true

help:
  enabled: true
  header: '&6Доступные команды:'
  format: '&e/%s'
  hover: '&7Нажмите, чтобы выполнить'
  footer: ''
  page-format: '&7Страница {page}/{pages}'
  page-size: 12

messages:
  deny: '&f▖ Неизвестная или неполная команда!'
  no-permission: '&cНедостаточно прав.'
  reload-success: '&aКонфиг MinequestCommandsHide перезагружен.'
  reload-failure: '&cНе удалось загрузить конфиг: %s'
  reload-usage: '&eИспользование: /mch reload'
  help-empty: '&7Нет доступных команд.'

groups:
  default:
    commands: [discord, link, tell, msg, reply, when, inspect, list, sit, hints]
  player:
    commands: [unlink, seed]
```

- Ключ группы — имя группы в LuckPerms (`default`, `player`, ...), набор групп задаётся вручную.
- Команды можно писать со слэшем, с namespace (`minecraft:msg`) или без — всё нормализуется.
- Алиасы перечисляются явно: `msg`, `tell`, `reply` — разные команды.
- Плейсхолдер `'%group'` в списке `commands` добавляет все команды группы, в которой он
  указан (по LuckPerms): права вида `minecraft.command.msg`,
  `velocity.command.server`, `plugin.command.kick`, `command.msg`
  (наследование групп в LuckPerms учитывается, отрицательные права — тоже).
- Плейсхолдер `'%group.<groupname>'` добавляет все команды указанной группы LuckPerms,
  например `'%group.vip'`.
- Плейсхолдер `'%ignore'` полностью отключает фильтрацию для игроков этой группы:
  плагин их игнорирует, видны и доступны все команды как в дефолте (включая обычный `/help`).
- Запись `'!command'` исключает команду из списка этой группы, даже если она есть
  в правах LuckPerms или указана явно.
- В `whitelist` игроку доступно объединение команд всех его групп (включая наследованные) и `default`.
- В `blacklist` из доступа убирается объединение перечисленных команд.

Пример с наследованием прав из LuckPerms:

```yaml
groups:
  default:
    commands:
      - '%group'
      - '!ban'
      - '!kick'
  player:
    commands:
      - '%group'
      - '%group.vip'
      - '!seed'
      - 'unlink'
  trusted:
    commands:
      - '%ignore'
```

## Сборка

Нужен JDK 25.

```bash
./gradlew build
```

Готовый jar: `build/libs/MinequestCommandsHide-1.2.0.jar`, а также копия в корне проекта.

Сразу на dev-сервер Velocity:

```bash
./gradlew build -PvelocityPluginsDir=/home/minequest/MinequestLocal/velocity/plugins
```

или

```bash
bash scripts/deploy-dev.sh
```

## Установка

1. Положить `LuckPerms-Velocity-*.jar` и `MinequestCommandsHide-1.2.0.jar` в `plugins/`.
2. Запустить прокси, при необходимости поправить `plugins/minequestcommandshide/config.yml`.
3. Выдать нужным группам права `mch.bypass` / `mch.reload`, если требуется.
4. `/mch reload` после правок конфига.

## Ограничения

- После `/mch reload` новое дерево команд уедет клиенту только при переподключении
  или смене сервера: Velocity не позволяет принудительно переслать пакет.
- Фильтруются корневые команды. Тонкие подкоманды сторонних плагинов не настраиваются.
- `/help` перехватывается прокси; если `help.enabled: false`, работает обычная логика режима.
- Плагин рассчитан на Velocity 4.4.1+ (поддержка Minecraft 26.4.1) и Java 25.

## Лицензия

MIT
