package com.codehun7er.node.replication;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ReplicationOperationStatus {
    private final String operationId;
    private final String key;
    private final String value;
    private final int requiredFollowerAcksForDurability;
    private final int requiredFollowerAcksForHotPath;
    private final Set<String> followerIds;
    private final Set<String> acknowledgedFollowerIds;
    private final Object monitor;

    public ReplicationOperationStatus(
            String operationId,
            String key,
            String value,
            Set<String> followerIds,
            int requiredFollowerAcksForDurability,
            int requiredFollowerAcksForHotPath
    ) {
        this.operationId = operationId;
        this.key = key;
        this.value = value;
        this.followerIds = Collections.unmodifiableSet(new LinkedHashSet<>(followerIds));
        this.requiredFollowerAcksForDurability = Math.max(0, requiredFollowerAcksForDurability);
        this.requiredFollowerAcksForHotPath = Math.max(0, requiredFollowerAcksForHotPath);
        this.acknowledgedFollowerIds = ConcurrentHashMap.newKeySet();
        this.monitor = new Object();
    }

    public boolean markFollowerAcknowledged(String followerNodeId) {
        boolean wasAdded = acknowledgedFollowerIds.add(followerNodeId);
        if (wasAdded) {
            synchronized (monitor) {
                monitor.notifyAll();
            }
        }
        return wasAdded;
    }

    public boolean awaitHotPathQuorum(long timeoutMilliseconds) {
        long deadlineTimestamp = System.currentTimeMillis() + timeoutMilliseconds;
        synchronized (monitor) {
            while (!hasHotPathQuorum()) {
                long remainingMilliseconds = deadlineTimestamp - System.currentTimeMillis();
                if (remainingMilliseconds <= 0) {
                    return false;
                }
                try {
                    monitor.wait(remainingMilliseconds);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return true;
        }
    }

    public boolean hasHotPathQuorum() {
        return acknowledgedFollowerIds.size() >= requiredFollowerAcksForHotPath;
    }

    public boolean hasDurabilityQuorum() {
        return acknowledgedFollowerIds.size() >= requiredFollowerAcksForDurability;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public Set<String> getFollowerIds() {
        return followerIds;
    }

    public Set<String> getAcknowledgedFollowerIdsSnapshot() {
        return new LinkedHashSet<>(acknowledgedFollowerIds);
    }
}
