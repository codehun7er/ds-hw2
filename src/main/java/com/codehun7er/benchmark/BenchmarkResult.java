package com.codehun7er.benchmark;

import com.codehun7er.node.replication.ReplicationMode;

public record BenchmarkResult(
        ReplicationMode replicationMode,
        int replicationFactor,
        int semiSyncAcknowledgements,
        int threads,
        double putRatio,
        int totalOperations,
        double throughputOperationsPerSecond,
        double averageMilliseconds,
        double p50Milliseconds,
        double p75Milliseconds,
        double p95Milliseconds,
        double p99Milliseconds
) {
    public String toCsvLine() {
        return String.format(
                "%s,%d,%d,%d,%.2f,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f",
                replicationMode.name().toLowerCase(),
                replicationFactor,
                semiSyncAcknowledgements,
                threads,
                putRatio,
                totalOperations,
                throughputOperationsPerSecond,
                averageMilliseconds,
                p50Milliseconds,
                p75Milliseconds,
                p95Milliseconds,
                p99Milliseconds
        );
    }
}
