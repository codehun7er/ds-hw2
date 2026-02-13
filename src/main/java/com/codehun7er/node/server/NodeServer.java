package com.codehun7er.node.server;

import com.codehun7er.common.net.JsonLineConnection;
import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.ErrorCode;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NodeServer {
    private static final Logger LOGGER = Logger.getLogger(NodeServer.class.getName());

    private final int listenPort;
    private final NodeRequestRouter nodeRequestRouter;
    private final ExecutorService connectionExecutorService;
    private final AtomicBoolean running;
    private ServerSocket serverSocket;

    public NodeServer(int listenPort, NodeRequestRouter nodeRequestRouter) {
        this.listenPort = listenPort;
        this.nodeRequestRouter = nodeRequestRouter;
        this.connectionExecutorService = Executors.newCachedThreadPool();
        this.running = new AtomicBoolean(false);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(listenPort);
        running.set(true);
        connectionExecutorService.submit(this::acceptLoop);
    }

    private void acceptLoop() {
        while (running.get()) {
            try {
                Socket acceptedSocket = serverSocket.accept();
                connectionExecutorService.submit(() -> handleSocket(acceptedSocket));
            } catch (IOException ioException) {
                if (running.get()) {
                    LOGGER.log(Level.WARNING, "Socket accept failed", ioException);
                }
            }
        }
    }

    private void handleSocket(Socket acceptedSocket) {
        try (Socket socket = acceptedSocket) {
            JsonLineConnection jsonLineConnection = new JsonLineConnection(socket);
            Envelope requestEnvelope = jsonLineConnection.readEnvelope();
            Envelope responseEnvelope = nodeRequestRouter.route(requestEnvelope);
            if (responseEnvelope == null) {
                responseEnvelope = Envelope.errorResponse(requestEnvelope == null ? null : requestEnvelope.getRequestId(), ErrorCode.BAD_REQUEST, "Handler returned null response");
            }
            jsonLineConnection.writeEnvelope(responseEnvelope);
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Connection handling failed", exception);
        }
    }

    public void stop() {
        running.set(false);
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignoredException) {
            }
        }
        connectionExecutorService.shutdownNow();
    }
}
