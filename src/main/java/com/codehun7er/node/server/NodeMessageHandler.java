package com.codehun7er.node.server;

import com.codehun7er.common.protocol.Envelope;

public interface NodeMessageHandler {
    Envelope handle(Envelope requestEnvelope);
}
