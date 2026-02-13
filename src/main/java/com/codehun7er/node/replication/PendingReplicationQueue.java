package com.codehun7er.node.replication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PendingReplicationQueue {
    private final ConcurrentHashMap<String, ReplicationOperationStatus> operationStatusByOperationId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Set<String>> pendingOperationIdsByFollower = new ConcurrentHashMap<>();

    public void registerOperation(ReplicationOperationStatus replicationOperationStatus) {
        operationStatusByOperationId.put(replicationOperationStatus.getOperationId(), replicationOperationStatus);
        for (String followerId : replicationOperationStatus.getFollowerIds()) {
            pendingOperationIdsByFollower.computeIfAbsent(followerId, ignoredValue -> ConcurrentHashMap.newKeySet())
                    .add(replicationOperationStatus.getOperationId());
        }
    }

    public void acknowledgeReplication(String operationId, String followerNodeId) {
        ReplicationOperationStatus replicationOperationStatus = operationStatusByOperationId.get(operationId);
        if (replicationOperationStatus == null) {
            return;
        }
        replicationOperationStatus.markFollowerAcknowledged(followerNodeId);
        Set<String> pendingOperationIdsForFollower = pendingOperationIdsByFollower.get(followerNodeId);
        if (pendingOperationIdsForFollower != null) {
            pendingOperationIdsForFollower.remove(operationId);
        }
        if (replicationOperationStatus.hasDurabilityQuorum()) {
            removeOperation(operationId);
        }
    }

    public List<PendingFollowerOperation> snapshotPendingFollowerOperations() {
        List<PendingFollowerOperation> pendingFollowerOperations = new ArrayList<>();
        for (Map.Entry<String, Set<String>> pendingByFollowerEntry : pendingOperationIdsByFollower.entrySet()) {
            String followerNodeId = pendingByFollowerEntry.getKey();
            for (String operationId : pendingByFollowerEntry.getValue()) {
                ReplicationOperationStatus operationStatus = operationStatusByOperationId.get(operationId);
                if (operationStatus != null) {
                    pendingFollowerOperations.add(new PendingFollowerOperation(followerNodeId, operationStatus));
                }
            }
        }
        return pendingFollowerOperations;
    }

    public void removeOperation(String operationId) {
        ReplicationOperationStatus removedOperationStatus = operationStatusByOperationId.remove(operationId);
        if (removedOperationStatus == null) {
            return;
        }
        for (String followerId : removedOperationStatus.getFollowerIds()) {
            Set<String> pendingOperationIdsForFollower = pendingOperationIdsByFollower.getOrDefault(followerId, Collections.emptySet());
            pendingOperationIdsForFollower.remove(operationId);
        }
    }

    public record PendingFollowerOperation(String followerNodeId, ReplicationOperationStatus replicationOperationStatus) {
    }
}
