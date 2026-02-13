package com.codehun7er.node.replication;

public class ReplicationConfig {
    private final ReplicationMode replicationMode;
    private final int replicationFactor;
    private final int semiSyncAcknowledgements;
    private final int hotPathTimeoutMilliseconds;
    private final int replicationDelayMinimumMilliseconds;
    private final int replicationDelayMaximumMilliseconds;

    public ReplicationConfig(
            ReplicationMode replicationMode,
            int replicationFactor,
            int semiSyncAcknowledgements,
            int hotPathTimeoutMilliseconds,
            int replicationDelayMinimumMilliseconds,
            int replicationDelayMaximumMilliseconds
    ) {
        this.replicationMode = replicationMode;
        this.replicationFactor = replicationFactor;
        this.semiSyncAcknowledgements = semiSyncAcknowledgements;
        this.hotPathTimeoutMilliseconds = hotPathTimeoutMilliseconds;
        this.replicationDelayMinimumMilliseconds = replicationDelayMinimumMilliseconds;
        this.replicationDelayMaximumMilliseconds = replicationDelayMaximumMilliseconds;
    }

    public static ReplicationConfig defaultConfig() {
        return new ReplicationConfig(ReplicationMode.ASYNC, 1, 1, 800, 0, 0);
    }

    public void validateForClusterSize(int clusterSize) {
        if (replicationFactor < 1) {
            throw new IllegalArgumentException("Replication factor must be at least 1");
        }
        if (replicationFactor > clusterSize) {
            throw new IllegalArgumentException("Replication factor cannot exceed cluster size");
        }
        if (replicationMode == ReplicationMode.SEMI_SYNC) {
            if (semiSyncAcknowledgements < 1) {
                throw new IllegalArgumentException("semi-sync acknowledgements must be at least 1");
            }
            if (semiSyncAcknowledgements > replicationFactor - 1) {
                throw new IllegalArgumentException("semi-sync acknowledgements cannot exceed RF-1");
            }
        }
        if (replicationDelayMinimumMilliseconds < 0 || replicationDelayMaximumMilliseconds < 0) {
            throw new IllegalArgumentException("Replication delay must be non-negative");
        }
        if (replicationDelayMinimumMilliseconds > replicationDelayMaximumMilliseconds) {
            throw new IllegalArgumentException("Replication delay min must not exceed max");
        }
        if (hotPathTimeoutMilliseconds <= 0) {
            throw new IllegalArgumentException("Hot path timeout must be positive");
        }
    }

    public ReplicationMode getReplicationMode() {
        return replicationMode;
    }

    public int getReplicationFactor() {
        return replicationFactor;
    }

    public int getSemiSyncAcknowledgements() {
        return semiSyncAcknowledgements;
    }

    public int getHotPathTimeoutMilliseconds() {
        return hotPathTimeoutMilliseconds;
    }

    public int getReplicationDelayMinimumMilliseconds() {
        return replicationDelayMinimumMilliseconds;
    }

    public int getReplicationDelayMaximumMilliseconds() {
        return replicationDelayMaximumMilliseconds;
    }

    public int getRequiredFollowerAcksForHotPath() {
        return switch (replicationMode) {
            case ASYNC -> 0;
            case SYNC -> Math.max(0, replicationFactor - 1);
            case SEMI_SYNC -> semiSyncAcknowledgements;
        };
    }

    public int getRequiredFollowerAcksForTargetReplicationFactor() {
        return Math.max(0, replicationFactor - 1);
    }

    public ReplicationConfig withMode(ReplicationMode updatedReplicationMode) {
        return new ReplicationConfig(
                updatedReplicationMode,
                replicationFactor,
                semiSyncAcknowledgements,
                hotPathTimeoutMilliseconds,
                replicationDelayMinimumMilliseconds,
                replicationDelayMaximumMilliseconds
        );
    }

    public ReplicationConfig withReplicationFactor(int updatedReplicationFactor) {
        return new ReplicationConfig(
                replicationMode,
                updatedReplicationFactor,
                semiSyncAcknowledgements,
                hotPathTimeoutMilliseconds,
                replicationDelayMinimumMilliseconds,
                replicationDelayMaximumMilliseconds
        );
    }

    public ReplicationConfig withSemiSyncAcknowledgements(int updatedSemiSyncAcknowledgements) {
        return new ReplicationConfig(
                replicationMode,
                replicationFactor,
                updatedSemiSyncAcknowledgements,
                hotPathTimeoutMilliseconds,
                replicationDelayMinimumMilliseconds,
                replicationDelayMaximumMilliseconds
        );
    }

    public ReplicationConfig withReplicationDelay(int updatedMinimumDelay, int updatedMaximumDelay) {
        return new ReplicationConfig(
                replicationMode,
                replicationFactor,
                semiSyncAcknowledgements,
                hotPathTimeoutMilliseconds,
                updatedMinimumDelay,
                updatedMaximumDelay
        );
    }
}
