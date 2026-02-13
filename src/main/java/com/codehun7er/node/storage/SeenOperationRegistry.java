package com.codehun7er.node.storage;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SeenOperationRegistry {
    private final ConcurrentHashMap<String, Long> firstSeenTimestampByOperationId = new ConcurrentHashMap<>();
    private final long timeToLiveMilliseconds;

    public SeenOperationRegistry(Duration timeToLiveDuration) {
        this.timeToLiveMilliseconds = timeToLiveDuration.toMillis();
    }

    public boolean registerIfAbsent(String operationId) {
        long nowTimestamp = System.currentTimeMillis();
        return firstSeenTimestampByOperationId.putIfAbsent(operationId, nowTimestamp) == null;
    }

    public void cleanupExpiredOperationIds() {
        long nowTimestamp = System.currentTimeMillis();
        for (Map.Entry<String, Long> entry : firstSeenTimestampByOperationId.entrySet()) {
            if (nowTimestamp - entry.getValue() > timeToLiveMilliseconds) {
                firstSeenTimestampByOperationId.remove(entry.getKey(), entry.getValue());
            }
        }
    }

    public int size() {
        return firstSeenTimestampByOperationId.size();
    }
}
