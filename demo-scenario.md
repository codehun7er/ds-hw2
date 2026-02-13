# Demo Scenarios

## Start processes

Run nodes in separate terminals:

```bash
./gradlew runNode --args='--nodeId node-a --host 127.0.0.1 --port 9001'
./gradlew runNode --args='--nodeId node-b --host 127.0.0.1 --port 9002'
./gradlew runNode --args='--nodeId node-c --host 127.0.0.1 --port 9003'
```

Run controller CLI:

```bash
./gradlew runController
```

## Initial setup in controller

```text
addNode node-a 127.0.0.1 9001
addNode node-b 127.0.0.1 9002
addNode node-c 127.0.0.1 9003
setLeader node-a
listNodes
```

Expected: `node-a` is leader, `node-b/node-c` are followers.

## Scenario 1 - follower rejects write

```text
put key1 value1 --target node-b
```

Expected: `ERROR NOT_LEADER ... leaderNodeId=node-a`.

## Scenario 2 - async lag + stale read

```text
setReplication async
setRF 3
setReplicationDelayMs 800 1200
put lagKey lagValue --target node-a
get lagKey --target node-b
```

Expected: first follower read may return `null`/old value.

After 1-2 seconds:

```text
get lagKey --target node-b
```

Expected: value appears.

## Scenario 3 - sync + RF

With all 3 nodes alive:

```text
setReplication sync
setRF 3
put syncKey syncValue --target node-a
```

Expected: `OK`.

Stop one follower process (`node-c`) and run:

```text
setRF 3
put syncKey2 syncValue2 --target node-a
```

Expected: `ERROR NOT_ENOUGH_REPLICAS`.

Then:

```text
setRF 2
put syncKey3 syncValue3 --target node-a
```

Expected: `OK` (leader + one alive follower).

Stop second follower (`node-b`) and run:

```text
setRF 2
put syncKey4 syncValue4 --target node-a
```

Expected: `ERROR NOT_ENOUGH_REPLICAS`.

## Scenario 4 - semi-sync: fast OK + background catch-up

### 4A. Fast OK after K ACKs

Important: set `RF` before switching to `semi-sync`, then set `K`.

```text
setRF 3
setReplication semi-sync
setSemiSyncAcks 1
setReplicationDelayMs 800 1200
put semiKey semiValue --target node-a
get semiKey --target node-c
```

Expected: `put` returns `OK` quickly after first follower ACK; immediate read from another follower may be stale.

### 4B. Catch-up after follower downtime

1. Stop `node-c`.
2. Execute:

```text
put semiKey2 semiValue2 --target node-a
```

3. Start `node-c` again, wait 2-3 seconds, then:

```text
get semiKey2 --target node-c
```

Expected: value appears after background retry replication.
