package com.codehun7er.node.server;

import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.ErrorCode;
import com.codehun7er.common.protocol.MessageType;

import java.util.EnumMap;
import java.util.Map;

public class NodeRequestRouter {
    private final Map<MessageType, NodeMessageHandler> handlerByMessageType;

    public NodeRequestRouter() {
        this.handlerByMessageType = new EnumMap<>(MessageType.class);
    }

    public void registerHandler(MessageType messageType, NodeMessageHandler nodeMessageHandler) {
        handlerByMessageType.put(messageType, nodeMessageHandler);
    }

    public Envelope route(Envelope requestEnvelope) {
        if (requestEnvelope == null) {
            return Envelope.errorResponse(null, ErrorCode.BAD_REQUEST, "Request payload is empty");
        }
        if (requestEnvelope.getType() == null) {
            return Envelope.errorResponse(requestEnvelope.getRequestId(), ErrorCode.BAD_REQUEST, "Request type is missing");
        }
        if (isClientRequestType(requestEnvelope.getType())) {
            if (requestEnvelope.getRequestId() == null || requestEnvelope.getRequestId().isBlank()) {
                return Envelope.errorResponse(null, ErrorCode.BAD_REQUEST, "requestId is required");
            }
            if (requestEnvelope.getClientId() == null || requestEnvelope.getClientId().isBlank()) {
                return Envelope.errorResponse(requestEnvelope.getRequestId(), ErrorCode.BAD_REQUEST, "clientId is required");
            }
        }
        NodeMessageHandler nodeMessageHandler = handlerByMessageType.get(requestEnvelope.getType());
        if (nodeMessageHandler == null) {
            return Envelope.errorResponse(requestEnvelope.getRequestId(), ErrorCode.BAD_REQUEST, "Unsupported request type");
        }
        return nodeMessageHandler.handle(requestEnvelope);
    }

    private boolean isClientRequestType(MessageType messageType) {
        return messageType == MessageType.CLIENT_PUT
                || messageType == MessageType.CLIENT_GET
                || messageType == MessageType.CLIENT_DUMP;
    }
}
