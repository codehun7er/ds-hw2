package com.codehun7er.node.server.handlers;

import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.node.server.NodeMessageHandler;
import com.codehun7er.node.storage.KeyValueStore;

public class ClientDumpHandler implements NodeMessageHandler {
    private final KeyValueStore keyValueStore;

    public ClientDumpHandler(KeyValueStore keyValueStore) {
        this.keyValueStore = keyValueStore;
    }

    @Override
    public Envelope handle(Envelope requestEnvelope) {
        return Envelope.dumpResponse(requestEnvelope.getRequestId(), keyValueStore.snapshot());
    }
}
