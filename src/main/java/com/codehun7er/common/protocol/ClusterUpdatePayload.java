package com.codehun7er.common.protocol;

import com.codehun7er.node.replication.ReplicationMode;

import java.util.LinkedHashMap;
import java.util.Map;

public class ClusterUpdatePayload {
    private Map<String, NodeEndpoint> nodesById = new LinkedHashMap<>();
    private String leaderNodeId;
    private ReplicationMode replicationMode;
    private int replicationFactor;
    private int semiSyncAcknowledgements;
    private int replicationDelayMinimumMilliseconds;
    private int replicationDelayMaximumMilliseconds;
    private int hotPathTimeoutMilliseconds;

    public Map<String, NodeEndpoint> getNodesById() {
        return nodesById;
    }

    public void setNodesById(Map<String, NodeEndpoint> nodesById) {
        this.nodesById = nodesById;
    }

    public String getLeaderNodeId() {
        return leaderNodeId;
    }

    public void setLeaderNodeId(String leaderNodeId) {
        this.leaderNodeId = leaderNodeId;
    }

    public ReplicationMode getReplicationMode() {
        return replicationMode;
    }

    public void setReplicationMode(ReplicationMode replicationMode) {
        this.replicationMode = replicationMode;
    }

    public int getReplicationFactor() {
        return replicationFactor;
    }

    public void setReplicationFactor(int replicationFactor) {
        this.replicationFactor = replicationFactor;
    }

    public int getSemiSyncAcknowledgements() {
        return semiSyncAcknowledgements;
    }

    public void setSemiSyncAcknowledgements(int semiSyncAcknowledgements) {
        this.semiSyncAcknowledgements = semiSyncAcknowledgements;
    }

    public int getReplicationDelayMinimumMilliseconds() {
        return replicationDelayMinimumMilliseconds;
    }

    public void setReplicationDelayMinimumMilliseconds(int replicationDelayMinimumMilliseconds) {
        this.replicationDelayMinimumMilliseconds = replicationDelayMinimumMilliseconds;
    }

    public int getReplicationDelayMaximumMilliseconds() {
        return replicationDelayMaximumMilliseconds;
    }

    public void setReplicationDelayMaximumMilliseconds(int replicationDelayMaximumMilliseconds) {
        this.replicationDelayMaximumMilliseconds = replicationDelayMaximumMilliseconds;
    }

    public int getHotPathTimeoutMilliseconds() {
        return hotPathTimeoutMilliseconds;
    }

    public void setHotPathTimeoutMilliseconds(int hotPathTimeoutMilliseconds) {
        this.hotPathTimeoutMilliseconds = hotPathTimeoutMilliseconds;
    }
}
