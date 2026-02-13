package com.codehun7er.cli.commands;

import com.codehun7er.cli.state.ControllerClusterState;
import com.codehun7er.common.net.TcpRequestClient;
import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.MessageType;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.common.protocol.StatusCode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ClusterBroadcastService {
    private final TcpRequestClient tcpRequestClient;

    public ClusterBroadcastService() {
        this.tcpRequestClient = new TcpRequestClient(1000);
    }

    public List<String> broadcastClusterUpdate(ControllerClusterState controllerClusterState) {
        List<String> failedNodeIds = new ArrayList<>();
        Map<String, NodeEndpoint> nodesByIdSnapshot = controllerClusterState.getNodesByIdSnapshot();
        for (NodeEndpoint nodeEndpoint : nodesByIdSnapshot.values()) {
            Envelope updateRequestEnvelope = new Envelope();
            updateRequestEnvelope.setRequestId(UUID.randomUUID().toString());
            updateRequestEnvelope.setClientId("cluster-controller");
            updateRequestEnvelope.setType(MessageType.CLUSTER_UPDATE);
            updateRequestEnvelope.setClusterUpdatePayload(controllerClusterState.toClusterUpdatePayload());
            try {
                Envelope responseEnvelope = tcpRequestClient.sendRequest(nodeEndpoint, updateRequestEnvelope);
                if (responseEnvelope == null || responseEnvelope.getStatus() != StatusCode.OK) {
                    failedNodeIds.add(nodeEndpoint.getNodeId());
                }
            } catch (IOException ioException) {
                failedNodeIds.add(nodeEndpoint.getNodeId());
            }
        }
        return failedNodeIds;
    }
}
