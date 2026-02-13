package com.codehun7er.node.server.handlers;

import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.ErrorCode;
import com.codehun7er.node.server.NodeMessageHandler;
import com.codehun7er.node.storage.KeyValueStore;

public class ClientGetHandler implements NodeMessageHandler {
    private final KeyValueStore keyValueStore;

    public ClientGetHandler(KeyValueStore keyValueStore) {
        this.keyValueStore = keyValueStore;
    }

    @Override
    public Envelope handle(Envelope requestEnvelope) {
        if (requestEnvelope.getKey() == null || requestEnvelope.getKey().isBlank()) {
            return Envelope.errorResponse(requestEnvelope.getRequestId(), ErrorCode.BAD_REQUEST, "GET requires non-empty key");
        }
        Envelope responseEnvelope = Envelope.okResponse(requestEnvelope.getRequestId());
        responseEnvelope.setKey(requestEnvelope.getKey());
        responseEnvelope.setValue(keyValueStore.get(requestEnvelope.getKey()));
        return responseEnvelope;
    }
}
