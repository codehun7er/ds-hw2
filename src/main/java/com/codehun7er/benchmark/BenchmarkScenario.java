package com.codehun7er.benchmark;

import com.codehun7er.node.replication.ReplicationMode;

public record BenchmarkScenario(
        ReplicationMode replicationMode,
        int replicationFactor,
        int semiSyncAcknowledgements,
        int threads,
        double putRatio,
        int totalOperations
) {
}
