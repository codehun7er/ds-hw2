package com.codehun7er.node.server.handlers;

import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.node.replication.ReplicationCoordinator;
import com.codehun7er.node.server.NodeMessageHandler;

public class ClientPutHandler implements NodeMessageHandler {
    private final ReplicationCoordinator replicationCoordinator;

    public ClientPutHandler(ReplicationCoordinator replicationCoordinator) {
        this.replicationCoordinator = replicationCoordinator;
    }

    @Override
    public Envelope handle(Envelope requestEnvelope) {
        return replicationCoordinator.processClientPut(requestEnvelope);
    }
}
