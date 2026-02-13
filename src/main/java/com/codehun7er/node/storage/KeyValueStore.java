package com.codehun7er.node.storage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KeyValueStore {
    private final ConcurrentHashMap<String, String> valueByKey = new ConcurrentHashMap<>();

    public void put(String key, String value) {
        valueByKey.put(key, value);
    }

    public String get(String key) {
        return valueByKey.get(key);
    }

    public Map<String, String> snapshot() {
        return new LinkedHashMap<>(valueByKey);
    }
}
