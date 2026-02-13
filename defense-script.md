# Скрипт защиты ДЗ (5-8 минут)

Этот документ можно использовать почти дословно на защите.

## 0) Что открыть заранее

- 4 терминала:
  - T1: `node-a`
  - T2: `node-b`
  - T3: `node-c`
  - T4: controller CLI
- Файлы в IDE:
  - `README.md`
  - `demo-scenario.md`
  - `report.md`
  - `benchmarks/results.csv`
- (Опционально) графики:
  - `benchmarks/throughput_vs_rf_write_heavy.png`
  - `benchmarks/throughput_vs_rf_read_heavy.png`
  - `benchmarks/p95_vs_rf_write_heavy.png`
  - `benchmarks/mode_comparison_rf3.png`

## 1) Короткое вступление (20-30 секунд)

Что говорить:

> В работе реализован single-leader in-memory KV store на TCP + JSON Lines.  
> Запись принимает только лидер, чтение доступно с любого узла.  
> Поддержаны режимы async, sync, semi-sync с RF и K, membership через CLI, ретраи репликации, dedup по operationId, бенчмарк и отчет.

## 2) Запуск системы (30-40 секунд)

В T1:

```bash
./gradlew runNode --args='--nodeId node-a --host 127.0.0.1 --port 9001'
```

В T2:

```bash
./gradlew runNode --args='--nodeId node-b --host 127.0.0.1 --port 9002'
```

В T3:

```bash
./gradlew runNode --args='--nodeId node-c --host 127.0.0.1 --port 9003'
```

В T4:

```bash
./gradlew runController
```

В контроллере:

```text
addNode node-a 127.0.0.1 9001
addNode node-b 127.0.0.1 9002
addNode node-c 127.0.0.1 9003
setLeader node-a
listNodes
```

Что сказать:

> Сейчас видно, что лидер назначен вручную (`node-a`), остальные follower.  
> После add/remove/setLeader/setReplication конфиг рассылается в узлы через `CLUSTER_UPDATE`.

## 3) Задача A + B (база, CLI, membership, лидер) (1-1.5 минуты)

В контроллере:

```text
put keyA valueA --target node-a
get keyA --target node-a
dump --target node-a
put keyFollower valueX --target node-b
```

Ожидание:

- `put/get/dump` -> `OK`
- запись в follower -> `ERROR NOT_LEADER ... leaderNodeId=node-a`

Что сказать:

> Это закрывает локальные KV операции и `--target` в CLI.  
> Для follower write выбран режим `NOT_LEADER`, как указано в README.

Проверка BAD_REQUEST (быстро, отдельной командой из любого терминала):

```bash
printf '{"requestId":"r1","type":"CLIENT_GET","key":"k"}\n' | nc 127.0.0.1 9001
```

Что сказать:

> Здесь нет `clientId`, узел возвращает `BAD_REQUEST`.  
> Аналогично без `requestId` вернется `BAD_REQUEST`.

## 4) Задача C (async + lag + retry) (1-1.5 минуты)

В контроллере:

```text
setReplication async
setRF 3
setReplicationDelayMs 800 1200
put lagKey lagValue --target node-a
get lagKey --target node-b
```

Через 1-2 секунды:

```text
get lagKey --target node-b
```

Ожидание:

- первое чтение с follower может быть `null`/старое
- второе чтение уже показывает значение

Что сказать:

> В async лидер отвечает сразу после локального apply, а репликация доезжает позже.  
> Это демонстрирует stale read.

Retry queue (коротко показать):

1. Остановить `node-c` (Ctrl+C в T3)
2. В контроллере:

```text
put retryKey retryValue --target node-a
```

3. Поднять `node-c` снова (команда запуска как выше), подождать 2-3 секунды
4. В контроллере:

```text
get retryKey --target node-c
```

Ожидание: значение появится после фонового догона.

## 5) Задача D (sync, semi-sync, RF, edge cases) (1.5-2 минуты)

### Sync + RF

```text
setReplication sync
setRF 3
put syncKey syncValue --target node-a
```

Ожидание: `OK`, если оба follower живы.

Остановить один follower (например `node-c`) и проверить:

```text
setRF 3
put syncFailKey v1 --target node-a
setRF 2
put syncOkKey v2 --target node-a
```

Ожидание:

- при `RF=3` -> `ERROR NOT_ENOUGH_REPLICAS`
- при `RF=2` -> `OK`

### Semi-sync + K

Важно: сначала RF, потом режим, потом K:

```text
setRF 3
setReplication semi-sync
setSemiSyncAcks 1
setReplicationDelayMs 800 1200
put semiKey semiValue --target node-a
get semiKey --target node-c
```

Что сказать:

> В semi-sync ответ клиенту после `K=1` ACK от follower, но до `RF` система дотягивает в фоне.  
> Поэтому быстрый `OK` возможен вместе со stale read на отстающем follower.

Проверка валидации K:

```text
setSemiSyncAcks 3
```

Ожидание: ошибка валидации (`K <= RF-1`).

## 6) Задача E (бенчмарк и отчет) (40-60 секунд)

В контроллере:

```text
benchmark run
```

Что показать:

- в ответе: `Scenarios=18`
- файл `benchmarks/results.csv`
- графики в `benchmarks/*.png`
- `report.md` с таблицей и объяснениями trade-offs

Что сказать:

> Сценарии соответствуют требованиям: 12 прогонов Part A + 6 прогонов Part B = 18.

## 7) Качество кода (20-30 секунд)

Что сказать:

> Код разделен по слоям: `network`, `protocol`, `node server/handlers`, `replication`, `storage`, `cli`, `benchmark`.  
> Потокобезопасность: `ConcurrentHashMap`, синхронизация состояния узла, ожидание quorum через monitor + timeout, фоновые ретраи по расписанию.  
> Это снижает риск гонок и зависаний в hot path.

## 8) Ответы на частые вопросы (шпаргалка)

- Почему в async stale reads?
  - Потому что ACK клиенту идет до подтверждения follower.
- Чем semi-sync лучше sync?
  - Меньше latency на hot path (ждем K), но durability до RF достигается в фоне.
- Почему sync медленнее при росте RF?
  - Нужно дождаться большего числа follower ACK до ответа клиенту.
- Что при недоступном follower?
  - Операции не теряются в рамках жизни лидера: pending queue + retry.
- Что с дубликатами репликации?
  - На follower есть dedup по `operationId` с TTL.

## 9) Финальная фраза (10 секунд)

> По чеклисту: follower write policy, async lag, sync/semi-sync + RF/K, retry/dedup, benchmark+report выполнены.  
> Готов ответить на вопросы по trade-offs и внутренней реализации.
