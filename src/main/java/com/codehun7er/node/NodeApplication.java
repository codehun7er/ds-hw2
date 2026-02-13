package com.codehun7er.node;

import com.codehun7er.common.protocol.MessageType;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.node.replication.PendingReplicationQueue;
import com.codehun7er.node.replication.ReplicationCoordinator;
import com.codehun7er.node.replication.ReplicationRetryWorker;
import com.codehun7er.node.server.NodeRequestRouter;
import com.codehun7er.node.server.NodeServer;
import com.codehun7er.node.server.handlers.ClientDumpHandler;
import com.codehun7er.node.server.handlers.ClientGetHandler;
import com.codehun7er.node.server.handlers.ClientPutHandler;
import com.codehun7er.node.server.handlers.ClusterUpdateHandler;
import com.codehun7er.node.server.handlers.ReplicationPutHandler;
import com.codehun7er.node.state.NodeRuntimeState;
import com.codehun7er.node.storage.KeyValueStore;
import com.codehun7er.node.storage.SeenOperationRegistry;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NodeApplication {
    private final NodeRuntimeState nodeRuntimeState;
    private final NodeServer nodeServer;
    private final ReplicationCoordinator replicationCoordinator;
    private final ReplicationRetryWorker replicationRetryWorker;
    private final SeenOperationRegistry seenOperationRegistry;
    private final ScheduledExecutorService seenOperationCleanupScheduledExecutorService;

    public NodeApplication(String nodeId, String host, int port) {
        NodeEndpoint localEndpoint = new NodeEndpoint(nodeId, host, port);
        this.nodeRuntimeState = new NodeRuntimeState(nodeId, localEndpoint);
        KeyValueStore keyValueStore = new KeyValueStore();
        this.seenOperationRegistry = new SeenOperationRegistry(Duration.ofMinutes(5));
        PendingReplicationQueue pendingReplicationQueue = new PendingReplicationQueue();
        this.replicationCoordinator = new ReplicationCoordinator(nodeRuntimeState, keyValueStore, pendingReplicationQueue);
        this.replicationRetryWorker = new ReplicationRetryWorker(pendingReplicationQueue, replicationCoordinator);

        NodeRequestRouter nodeRequestRouter = new NodeRequestRouter();
        nodeRequestRouter.registerHandler(MessageType.CLIENT_PUT, new ClientPutHandler(replicationCoordinator));
        nodeRequestRouter.registerHandler(MessageType.CLIENT_GET, new ClientGetHandler(keyValueStore));
        nodeRequestRouter.registerHandler(MessageType.CLIENT_DUMP, new ClientDumpHandler(keyValueStore));
        nodeRequestRouter.registerHandler(MessageType.REPL_PUT, new ReplicationPutHandler(nodeRuntimeState, keyValueStore, seenOperationRegistry));
        nodeRequestRouter.registerHandler(MessageType.CLUSTER_UPDATE, new ClusterUpdateHandler(nodeRuntimeState));
        this.nodeServer = new NodeServer(port, nodeRequestRouter);

        this.seenOperationCleanupScheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() throws IOException {
        nodeServer.start();
        replicationRetryWorker.start();
        seenOperationCleanupScheduledExecutorService.scheduleAtFixedRate(
                seenOperationRegistry::cleanupExpiredOperationIds,
                30,
                30,
                TimeUnit.SECONDS
        );
    }

    public void stop() {
        seenOperationCleanupScheduledExecutorService.shutdownNow();
        replicationRetryWorker.stop();
        replicationCoordinator.shutdown();
        nodeServer.stop();
    }

    public NodeRuntimeState getNodeRuntimeState() {
        return nodeRuntimeState;
    }
}
