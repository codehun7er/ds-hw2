package com.codehun7er.node.replication;

public enum ReplicationMode {
    ASYNC,
    SEMI_SYNC,
    SYNC;

    public static ReplicationMode fromCliValue(String value) {
        return switch (value.toLowerCase()) {
            case "async" -> ASYNC;
            case "semi-sync" -> SEMI_SYNC;
            case "sync" -> SYNC;
            default -> throw new IllegalArgumentException("Unsupported replication mode: " + value);
        };
    }
}
