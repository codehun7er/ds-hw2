package com.codehun7er.integration;

import com.codehun7er.common.net.TcpRequestClient;
import com.codehun7er.common.protocol.ClusterUpdatePayload;
import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.ErrorCode;
import com.codehun7er.common.protocol.MessageType;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.common.protocol.StatusCode;
import com.codehun7er.node.NodeApplication;
import com.codehun7er.node.replication.ReplicationMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SingleLeaderReplicationIntegrationTest {
    private final List<NodeApplication> startedNodeApplications = new ArrayList<>();
    private final TcpRequestClient tcpRequestClient = new TcpRequestClient(2000);

    @AfterEach
    void tearDown() {
        for (NodeApplication startedNodeApplication : startedNodeApplications) {
            startedNodeApplication.stop();
        }
        startedNodeApplications.clear();
    }

    @Test
    void followerShouldRejectPutWithNotLeaderError() throws Exception {
        NodeEndpoint nodeA = startNode("node-a");
        NodeEndpoint nodeB = startNode("node-b");
        NodeEndpoint nodeC = startNode("node-c");

        Map<String, NodeEndpoint> nodesById = mapNodes(nodeA, nodeB, nodeC);
        broadcastUpdateToRunningNodes(nodesById, "node-a", ReplicationMode.ASYNC, 1, 1, 0, 0);

        Envelope putResponse = sendPut(nodeB, "follower-reject-key", "value-1", "test-client");

        assertThat(putResponse.getStatus()).isEqualTo(StatusCode.ERROR);
        assertThat(putResponse.getErrorCode()).isEqualTo(ErrorCode.NOT_LEADER);
        assertThat(putResponse.getLeaderNodeId()).isEqualTo("node-a");
    }

    @Test
    void asyncModeShouldDemonstrateReplicationLagOnFollowerRead() throws Exception {
        NodeEndpoint nodeA = startNode("node-a");
        NodeEndpoint nodeB = startNode("node-b");
        NodeEndpoint nodeC = startNode("node-c");

        Map<String, NodeEndpoint> nodesById = mapNodes(nodeA, nodeB, nodeC);
        broadcastUpdateToRunningNodes(nodesById, "node-a", ReplicationMode.ASYNC, 3, 1, 1000, 1200);

        Envelope putResponse = sendPut(nodeA, "lag-key", "lag-value", "test-client");
        assertThat(putResponse.getStatus()).isEqualTo(StatusCode.OK);

        Envelope immediateFollowerRead = sendGet(nodeB, "lag-key", "test-client");
        assertThat(immediateFollowerRead.getStatus()).isEqualTo(StatusCode.OK);
        assertThat(immediateFollowerRead.getValue()).isNull();

        Thread.sleep(1500);
        Envelope delayedFollowerRead = sendGet(nodeB, "lag-key", "test-client");
        assertThat(delayedFollowerRead.getStatus()).isEqualTo(StatusCode.OK);
        assertThat(delayedFollowerRead.getValue()).isEqualTo("lag-value");
    }

    @Test
    void syncModeShouldFailWhenRequiredAcknowledgementsAreNotReached() throws Exception {
        NodeEndpoint nodeA = startNode("node-a");
        NodeEndpoint nodeB = startNode("node-b");
        NodeEndpoint nodeC = new NodeEndpoint("node-c", "127.0.0.1", nextFreePort());

        Map<String, NodeEndpoint> nodesById = mapNodes(nodeA, nodeB, nodeC);
        broadcastUpdateToRunningNodes(nodesById, "node-a", ReplicationMode.SYNC, 3, 1, 0, 0);

        Envelope putResponse = sendPut(nodeA, "sync-quorum-key", "sync-quorum-value", "test-client");
        assertThat(putResponse.getStatus()).isEqualTo(StatusCode.ERROR);
        assertThat(putResponse.getErrorCode()).isEqualTo(ErrorCode.NOT_ENOUGH_REPLICAS);
    }

    @Test
    void semiSyncShouldReturnOkAfterKAcknowledgementsAndCatchUpUnavailableFollower() throws Exception {
        NodeEndpoint nodeA = startNode("node-a");
        NodeEndpoint nodeB = startNode("node-b");
        NodeEndpoint nodeC = new NodeEndpoint("node-c", "127.0.0.1", nextFreePort());

        Map<String, NodeEndpoint> nodesById = mapNodes(nodeA, nodeB, nodeC);
        broadcastUpdateToRunningNodes(nodesById, "node-a", ReplicationMode.SEMI_SYNC, 3, 1, 0, 0);

        Envelope putResponse = sendPut(nodeA, "semi-sync-key", "semi-sync-value", "test-client");
        assertThat(putResponse.getStatus()).isEqualTo(StatusCode.OK);

        NodeEndpoint startedNodeC = startNode("node-c", nodeC.getPort());
        broadcastUpdateToRunningNodes(mapNodes(nodeA, nodeB, startedNodeC), "node-a", ReplicationMode.SEMI_SYNC, 3, 1, 0, 0);

        boolean followerCaughtUp = waitUntilValueAppears(startedNodeC, "semi-sync-key", "semi-sync-value", 3000);
        assertThat(followerCaughtUp).isTrue();
    }

    private NodeEndpoint startNode(String nodeId) throws IOException {
        return startNode(nodeId, nextFreePort());
    }

    private NodeEndpoint startNode(String nodeId, int port) throws IOException {
        NodeApplication nodeApplication = new NodeApplication(nodeId, "127.0.0.1", port);
        nodeApplication.start();
        startedNodeApplications.add(nodeApplication);
        return new NodeEndpoint(nodeId, "127.0.0.1", port);
    }

    private void broadcastUpdateToRunningNodes(
            Map<String, NodeEndpoint> nodesById,
            String leaderNodeId,
            ReplicationMode replicationMode,
            int replicationFactor,
            int semiSyncAcknowledgements,
            int minimumDelayMilliseconds,
            int maximumDelayMilliseconds
    ) throws IOException {
        ClusterUpdatePayload clusterUpdatePayload = new ClusterUpdatePayload();
        clusterUpdatePayload.setNodesById(new LinkedHashMap<>(nodesById));
        clusterUpdatePayload.setLeaderNodeId(leaderNodeId);
        clusterUpdatePayload.setReplicationMode(replicationMode);
        clusterUpdatePayload.setReplicationFactor(replicationFactor);
        clusterUpdatePayload.setSemiSyncAcknowledgements(semiSyncAcknowledgements);
        clusterUpdatePayload.setReplicationDelayMinimumMilliseconds(minimumDelayMilliseconds);
        clusterUpdatePayload.setReplicationDelayMaximumMilliseconds(maximumDelayMilliseconds);
        clusterUpdatePayload.setHotPathTimeoutMilliseconds(800);

        for (NodeApplication startedNodeApplication : startedNodeApplications) {
            String localNodeId = startedNodeApplication.getNodeRuntimeState().getLocalNodeId();
            NodeEndpoint targetEndpoint = nodesById.get(localNodeId);
            if (targetEndpoint == null) {
                continue;
            }
            Envelope updateRequest = new Envelope();
            updateRequest.setRequestId(UUID.randomUUID().toString());
            updateRequest.setClientId("test-controller");
            updateRequest.setType(MessageType.CLUSTER_UPDATE);
            updateRequest.setClusterUpdatePayload(clusterUpdatePayload);

            Envelope updateResponse = tcpRequestClient.sendRequest(targetEndpoint, updateRequest);
            assertThat(updateResponse.getStatus()).isEqualTo(StatusCode.OK);
        }
    }

    private Envelope sendPut(NodeEndpoint targetEndpoint, String key, String value, String clientId) throws IOException {
        Envelope requestEnvelope = new Envelope();
        requestEnvelope.setRequestId(UUID.randomUUID().toString());
        requestEnvelope.setClientId(clientId);
        requestEnvelope.setType(MessageType.CLIENT_PUT);
        requestEnvelope.setKey(key);
        requestEnvelope.setValue(value);
        return tcpRequestClient.sendRequest(targetEndpoint, requestEnvelope);
    }

    private Envelope sendGet(NodeEndpoint targetEndpoint, String key, String clientId) throws IOException {
        Envelope requestEnvelope = new Envelope();
        requestEnvelope.setRequestId(UUID.randomUUID().toString());
        requestEnvelope.setClientId(clientId);
        requestEnvelope.setType(MessageType.CLIENT_GET);
        requestEnvelope.setKey(key);
        return tcpRequestClient.sendRequest(targetEndpoint, requestEnvelope);
    }

    private boolean waitUntilValueAppears(NodeEndpoint targetEndpoint, String key, String expectedValue, long timeoutMilliseconds) throws IOException, InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMilliseconds;
        while (System.currentTimeMillis() < deadline) {
            Envelope responseEnvelope = sendGet(targetEndpoint, key, "test-client");
            if (responseEnvelope.getStatus() == StatusCode.OK && expectedValue.equals(responseEnvelope.getValue())) {
                return true;
            }
            Thread.sleep(100);
        }
        return false;
    }

    private Map<String, NodeEndpoint> mapNodes(NodeEndpoint... nodeEndpoints) {
        Map<String, NodeEndpoint> nodesById = new LinkedHashMap<>();
        for (NodeEndpoint nodeEndpoint : nodeEndpoints) {
            nodesById.put(nodeEndpoint.getNodeId(), nodeEndpoint);
        }
        return nodesById;
    }

    private int nextFreePort() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        }
    }
}
