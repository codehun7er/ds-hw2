package com.codehun7er.node.replication;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

class ReplicationConfigTest {
    @Test
    void shouldValidateSemiSyncAcknowledgementsRange() {
        ReplicationConfig replicationConfig = new ReplicationConfig(ReplicationMode.SEMI_SYNC, 3, 1, 800, 0, 0);
        replicationConfig.validateForClusterSize(3);

        ReplicationConfig invalidLow = new ReplicationConfig(ReplicationMode.SEMI_SYNC, 3, 0, 800, 0, 0);
        ReplicationConfig invalidHigh = new ReplicationConfig(ReplicationMode.SEMI_SYNC, 3, 3, 800, 0, 0);

        assertThatThrownBy(() -> invalidLow.validateForClusterSize(3)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> invalidHigh.validateForClusterSize(3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldValidateReplicationFactorAgainstClusterSize() {
        ReplicationConfig replicationConfig = new ReplicationConfig(ReplicationMode.SYNC, 4, 1, 800, 0, 0);
        assertThatThrownBy(() -> replicationConfig.validateForClusterSize(3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldComputeRequiredHotPathAcknowledgements() {
        ReplicationConfig asyncConfig = new ReplicationConfig(ReplicationMode.ASYNC, 3, 1, 800, 0, 0);
        ReplicationConfig syncConfig = new ReplicationConfig(ReplicationMode.SYNC, 3, 1, 800, 0, 0);
        ReplicationConfig semiSyncConfig = new ReplicationConfig(ReplicationMode.SEMI_SYNC, 3, 1, 800, 0, 0);

        assertThat(asyncConfig.getRequiredFollowerAcksForHotPath()).isEqualTo(0);
        assertThat(syncConfig.getRequiredFollowerAcksForHotPath()).isEqualTo(2);
        assertThat(semiSyncConfig.getRequiredFollowerAcksForHotPath()).isEqualTo(1);
    }
}
