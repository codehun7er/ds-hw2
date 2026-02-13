package com.codehun7er.node.state;

import com.codehun7er.common.protocol.ClusterUpdatePayload;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.node.replication.ReplicationConfig;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NodeRuntimeState {
    private final String localNodeId;
    private Map<String, NodeEndpoint> nodesById;
    private String leaderNodeId;
    private ReplicationConfig replicationConfig;

    public NodeRuntimeState(String localNodeId, NodeEndpoint localEndpoint) {
        this.localNodeId = localNodeId;
        this.nodesById = new LinkedHashMap<>();
        this.nodesById.put(localNodeId, localEndpoint);
        this.leaderNodeId = localNodeId;
        this.replicationConfig = ReplicationConfig.defaultConfig();
    }

    public synchronized void applyClusterUpdate(ClusterUpdatePayload clusterUpdatePayload) {
        Map<String, NodeEndpoint> updatedNodesById = new LinkedHashMap<>(clusterUpdatePayload.getNodesById());
        if (!updatedNodesById.containsKey(localNodeId)) {
            NodeEndpoint localEndpoint = nodesById.get(localNodeId);
            if (localEndpoint != null) {
                updatedNodesById.put(localNodeId, localEndpoint);
            }
        }
        ReplicationConfig updatedReplicationConfig = new ReplicationConfig(
                clusterUpdatePayload.getReplicationMode(),
                clusterUpdatePayload.getReplicationFactor(),
                clusterUpdatePayload.getSemiSyncAcknowledgements(),
                clusterUpdatePayload.getHotPathTimeoutMilliseconds(),
                clusterUpdatePayload.getReplicationDelayMinimumMilliseconds(),
                clusterUpdatePayload.getReplicationDelayMaximumMilliseconds()
        );
        updatedReplicationConfig.validateForClusterSize(updatedNodesById.size());
        this.nodesById = updatedNodesById;
        this.leaderNodeId = clusterUpdatePayload.getLeaderNodeId();
        this.replicationConfig = updatedReplicationConfig;
    }

    public synchronized String getLocalNodeId() {
        return localNodeId;
    }

    public synchronized boolean isLeader() {
        return localNodeId.equals(leaderNodeId);
    }

    public synchronized String getLeaderNodeId() {
        return leaderNodeId;
    }

    public synchronized NodeEndpoint getLeaderEndpoint() {
        return nodesById.get(leaderNodeId);
    }

    public synchronized Map<String, NodeEndpoint> getNodesByIdSnapshot() {
        return new LinkedHashMap<>(nodesById);
    }

    public synchronized List<NodeEndpoint> getFollowerEndpointsSnapshot() {
        List<NodeEndpoint> followerEndpoints = new ArrayList<>();
        for (NodeEndpoint nodeEndpoint : nodesById.values()) {
            if (!nodeEndpoint.getNodeId().equals(localNodeId)) {
                followerEndpoints.add(nodeEndpoint);
            }
        }
        return followerEndpoints;
    }

    public synchronized NodeEndpoint getNodeEndpoint(String nodeId) {
        return nodesById.get(nodeId);
    }

    public synchronized int getClusterSize() {
        return nodesById.size();
    }

    public synchronized ReplicationConfig getReplicationConfigSnapshot() {
        return replicationConfig;
    }
}
