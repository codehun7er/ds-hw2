package com.codehun7er.cli.state;

import com.codehun7er.common.protocol.ClusterUpdatePayload;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.node.replication.ReplicationConfig;
import com.codehun7er.node.replication.ReplicationMode;

import java.util.LinkedHashMap;
import java.util.Map;

public class ControllerClusterState {
    private final LinkedHashMap<String, NodeEndpoint> nodesById;
    private String leaderNodeId;
    private ReplicationConfig replicationConfig;

    public ControllerClusterState() {
        this.nodesById = new LinkedHashMap<>();
        this.replicationConfig = ReplicationConfig.defaultConfig();
    }

    public synchronized void addNode(String nodeId, String host, int port) {
        if (nodeId == null || nodeId.isBlank()) {
            throw new IllegalArgumentException("nodeId cannot be empty");
        }
        if (nodesById.containsKey(nodeId)) {
            throw new IllegalArgumentException("Node already exists: " + nodeId);
        }
        nodesById.put(nodeId, new NodeEndpoint(nodeId, host, port));
        if (leaderNodeId == null) {
            leaderNodeId = nodeId;
        }
        validateReplicationConfig();
    }

    public synchronized void removeNode(String nodeId) {
        if (nodesById.remove(nodeId) == null) {
            throw new IllegalArgumentException("Unknown node: " + nodeId);
        }
        if (nodeId.equals(leaderNodeId)) {
            leaderNodeId = nodesById.isEmpty() ? null : nodesById.keySet().iterator().next();
        }
        validateReplicationConfig();
    }

    public synchronized void setLeader(String nodeId) {
        if (!nodesById.containsKey(nodeId)) {
            throw new IllegalArgumentException("Unknown node: " + nodeId);
        }
        leaderNodeId = nodeId;
    }

    public synchronized void setReplicationMode(ReplicationMode replicationMode) {
        replicationConfig = replicationConfig.withMode(replicationMode);
        validateReplicationConfig();
    }

    public synchronized void setReplicationFactor(int replicationFactor) {
        replicationConfig = replicationConfig.withReplicationFactor(replicationFactor);
        validateReplicationConfig();
    }

    public synchronized void setSemiSyncAcknowledgements(int semiSyncAcknowledgements) {
        replicationConfig = replicationConfig.withSemiSyncAcknowledgements(semiSyncAcknowledgements);
        validateReplicationConfig();
    }

    public synchronized void setReplicationDelay(int minimumDelayMilliseconds, int maximumDelayMilliseconds) {
        replicationConfig = replicationConfig.withReplicationDelay(minimumDelayMilliseconds, maximumDelayMilliseconds);
        validateReplicationConfig();
    }

    public synchronized void validateReplicationConfig() {
        replicationConfig.validateForClusterSize(Math.max(1, nodesById.size()));
    }

    public synchronized ClusterUpdatePayload toClusterUpdatePayload() {
        ClusterUpdatePayload clusterUpdatePayload = new ClusterUpdatePayload();
        clusterUpdatePayload.setNodesById(new LinkedHashMap<>(nodesById));
        clusterUpdatePayload.setLeaderNodeId(leaderNodeId);
        clusterUpdatePayload.setReplicationMode(replicationConfig.getReplicationMode());
        clusterUpdatePayload.setReplicationFactor(replicationConfig.getReplicationFactor());
        clusterUpdatePayload.setSemiSyncAcknowledgements(replicationConfig.getSemiSyncAcknowledgements());
        clusterUpdatePayload.setReplicationDelayMinimumMilliseconds(replicationConfig.getReplicationDelayMinimumMilliseconds());
        clusterUpdatePayload.setReplicationDelayMaximumMilliseconds(replicationConfig.getReplicationDelayMaximumMilliseconds());
        clusterUpdatePayload.setHotPathTimeoutMilliseconds(replicationConfig.getHotPathTimeoutMilliseconds());
        return clusterUpdatePayload;
    }

    public synchronized Map<String, NodeEndpoint> getNodesByIdSnapshot() {
        return new LinkedHashMap<>(nodesById);
    }

    public synchronized String getLeaderNodeId() {
        return leaderNodeId;
    }

    public synchronized ReplicationConfig getReplicationConfigSnapshot() {
        return replicationConfig;
    }

    public synchronized NodeEndpoint getNodeEndpoint(String nodeId) {
        return nodesById.get(nodeId);
    }
}
