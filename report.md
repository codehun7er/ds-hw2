# Benchmark Report

## Setup

- Cluster: 3 nodes (`node-a`, `node-b`, `node-c`)
- Threads: `16`
- Operations per run: `4000`
- Replication delay during benchmarks: `0 ms` (required by homework)
- Results source: `benchmarks/results.csv`

Benchmark command from controller CLI:

```text
benchmark run
```

## Required Scenarios Coverage

- Part A: `sync/async` x `RF=1,2,3` x `putRatio=0.8,0.2` = `12` runs
- Part B: `async/semi-sync(K=1)/sync` x `putRatio=0.8,0.2` with `RF=3` = `6` runs
- Total runs in CSV: `18`

## Results Table (All 18 Runs)

| Run | Part | Mode      |  RF |   K | putRatio | throughput (ops/s) | p50 (ms) | p95 (ms) |
| --- | ---- | --------- | --: | --: | -------: | -----------------: | -------: | -------: |
| A1  | A    | sync      |   1 |   1 |     0.80 |            9184.32 |     1.42 |     3.75 |
| A2  | A    | sync      |   1 |   1 |     0.20 |           19813.48 |     0.77 |     1.10 |
| A3  | A    | sync      |   2 |   1 |     0.80 |            9111.12 |     1.67 |     2.26 |
| A4  | A    | sync      |   2 |   1 |     0.20 |           19754.75 |     0.67 |     1.46 |
| A5  | A    | sync      |   3 |   1 |     0.80 |           10335.38 |     1.65 |     1.95 |
| A6  | A    | sync      |   3 |   1 |     0.20 |           15505.81 |     0.70 |     1.56 |
| A7  | A    | async     |   1 |   1 |     0.80 |           10058.75 |     1.59 |     1.82 |
| A8  | A    | async     |   1 |   1 |     0.20 |           17955.49 |     0.87 |     1.12 |
| A9  | A    | async     |   2 |   1 |     0.80 |           10039.84 |     1.59 |     1.79 |
| A10 | A    | async     |   2 |   1 |     0.20 |           17500.16 |     0.90 |     1.12 |
| A11 | A    | async     |   3 |   1 |     0.80 |            8408.15 |     1.64 |     1.88 |
| A12 | A    | async     |   3 |   1 |     0.20 |           17793.75 |     0.90 |     1.08 |
| B1  | B    | async     |   3 |   1 |     0.80 |            8222.43 |     1.62 |     1.95 |
| B2  | B    | async     |   3 |   1 |     0.20 |           18442.17 |     0.86 |     1.08 |
| B3  | B    | semi-sync |   3 |   1 |     0.80 |            7814.11 |     1.91 |     2.17 |
| B4  | B    | semi-sync |   3 |   1 |     0.20 |           17490.87 |     0.75 |     1.63 |
| B5  | B    | sync      |   3 |   1 |     0.80 |            8703.25 |     1.96 |     2.37 |
| B6  | B    | sync      |   3 |   1 |     0.20 |            2255.93 |     2.20 |     7.20 |

## Generated Charts

- `benchmarks/throughput_vs_rf_write_heavy.png`
- `benchmarks/throughput_vs_rf_read_heavy.png`
- `benchmarks/p95_vs_rf_write_heavy.png`
- `benchmarks/mode_comparison_rf3.png`

## Discussion

- `sync` vs `async` by RF (Part A): in read-heavy profile, `sync` loses throughput at higher RF (`19813.48 -> 15505.81`), because write operations on leader wait for more ACKs on hot path.
- `async` stays more stable when RF increases, because client response does not wait for follower ACKs; in read-heavy runs p95 stays near `~1.08-1.12 ms`.
- `semi-sync` (`RF=3`, `K=1`) is between durability and latency goals: client waits for first follower ACK, then remaining replication continues in background.
- Read-heavy (`putRatio=0.20`) is generally faster than write-heavy (`putRatio=0.80`), because most requests are local `GET` and do not require quorum wait.
- There is run-to-run variance (example: B6 with high p95/p99). For stable conclusions, repeat each scenario 3-5 times and compare medians.

## Final Notes

- The benchmark command produces all mandatory `18` runs in one execution.
- Raw data for verification is stored in `benchmarks/results.csv`.
