package com.codehun7er.node.replication;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReplicationRetryWorker {
    private final PendingReplicationQueue pendingReplicationQueue;
    private final ReplicationCoordinator replicationCoordinator;
    private final ScheduledExecutorService retryScheduledExecutorService;

    public ReplicationRetryWorker(PendingReplicationQueue pendingReplicationQueue, ReplicationCoordinator replicationCoordinator) {
        this.pendingReplicationQueue = pendingReplicationQueue;
        this.replicationCoordinator = replicationCoordinator;
        this.retryScheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() {
        retryScheduledExecutorService.scheduleAtFixedRate(this::retryPendingOperations, 200, 200, TimeUnit.MILLISECONDS);
    }

    private void retryPendingOperations() {
        List<PendingReplicationQueue.PendingFollowerOperation> pendingFollowerOperations = pendingReplicationQueue.snapshotPendingFollowerOperations();
        for (PendingReplicationQueue.PendingFollowerOperation pendingFollowerOperation : pendingFollowerOperations) {
            replicationCoordinator.retryPendingReplicationToFollower(pendingFollowerOperation);
        }
    }

    public void stop() {
        retryScheduledExecutorService.shutdownNow();
    }
}
