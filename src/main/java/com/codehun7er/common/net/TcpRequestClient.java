package com.codehun7er.common.net;

import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.NodeEndpoint;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class TcpRequestClient {
    private final int socketTimeoutMilliseconds;

    public TcpRequestClient(int socketTimeoutMilliseconds) {
        this.socketTimeoutMilliseconds = socketTimeoutMilliseconds;
    }

    public Envelope sendRequest(NodeEndpoint targetEndpoint, Envelope requestEnvelope) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(targetEndpoint.getHost(), targetEndpoint.getPort()), socketTimeoutMilliseconds);
            socket.setSoTimeout(socketTimeoutMilliseconds);
            JsonLineConnection jsonLineConnection = new JsonLineConnection(socket);
            jsonLineConnection.writeEnvelope(requestEnvelope);
            return jsonLineConnection.readEnvelope();
        }
    }
}
