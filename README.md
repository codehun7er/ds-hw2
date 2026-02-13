# Single-Leader In-Memory KV Store

## Build

```bash
./gradlew clean build
```

## Run nodes

```bash
./gradlew runNode --args='--nodeId node-a --host 127.0.0.1 --port 9001'
./gradlew runNode --args='--nodeId node-b --host 127.0.0.1 --port 9002'
./gradlew runNode --args='--nodeId node-c --host 127.0.0.1 --port 9003'
```

## Run controller CLI

```bash
./gradlew runController
```

## Controller commands

```text
addNode <nodeId> <host> <port>
removeNode <nodeId>
listNodes
setLeader <nodeId>
setReplication async|semi-sync|sync
setRF <int>
setSemiSyncAcks <int>
setReplicationDelayMs <min> <max>
put <key> <value> [--target <nodeId>] [--client <clientId>]
get <key> [--target <nodeId>] [--client <clientId>]
dump [--target <nodeId>]
benchmark run
exit
```

## Protocol

Transport: TCP socket, JSON Lines format.

Client request required fields:
- `requestId`
- `clientId`
- `type` (`CLIENT_PUT`, `CLIENT_GET`, `CLIENT_DUMP`)

Replication request required fields:
- `operationId`
- `originNodeId`
- `operationType` (`PUT`)
- `key`
- `value`

Response fields:
- `requestId`
- `status` (`OK` or `ERROR`)
- `errorCode` for errors (`NOT_LEADER`, `NOT_ENOUGH_REPLICAS`, `TIMEOUT`, `BAD_REQUEST`, `UNKNOWN_NODE`)

## Architecture

Main components:
- `NodeMain` / `NodeApplication`: node process and TCP server
- `ControllerMain`: CLI and cluster controller
- `NodeRequestRouter` + handlers: message routing
- `ReplicationCoordinator`: leader write path and ack waiting for sync/semi-sync
- `ReplicationRetryWorker`: pending replication retries each 200ms
- `SeenOperationRegistry`: follower dedup by `operationId` with 5 minute TTL
- `BenchmarkRunner`: required benchmark scenarios, CSV and charts

## Follower write behavior

Follower always returns `NOT_LEADER` for `CLIENT_PUT` and includes `leaderNodeId`.

## Benchmark

1. Start 3 nodes.
2. In controller CLI configure cluster and run:

```text
addNode node-a 127.0.0.1 9001
addNode node-b 127.0.0.1 9002
addNode node-c 127.0.0.1 9003
setLeader node-a
benchmark run
```

Generated files:
- `benchmarks/results.csv`
- `benchmarks/throughput_vs_rf_write_heavy.png`
- `benchmarks/throughput_vs_rf_read_heavy.png`
- `benchmarks/p95_vs_rf_write_heavy.png`
- `benchmarks/mode_comparison_rf3.png`
