package com.codehun7er.benchmark;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LatencyRecorder {
    private final List<Double> latencyMillisecondsValues;

    public LatencyRecorder() {
        this.latencyMillisecondsValues = Collections.synchronizedList(new ArrayList<>());
    }

    public void recordLatencyNanoseconds(long latencyNanoseconds) {
        latencyMillisecondsValues.add(latencyNanoseconds / 1_000_000.0);
    }

    public double averageMilliseconds() {
        if (latencyMillisecondsValues.isEmpty()) {
            return 0;
        }
        double total = 0;
        synchronized (latencyMillisecondsValues) {
            for (double latencyMilliseconds : latencyMillisecondsValues) {
                total += latencyMilliseconds;
            }
        }
        return total / latencyMillisecondsValues.size();
    }

    public double percentileMilliseconds(double percentile) {
        if (latencyMillisecondsValues.isEmpty()) {
            return 0;
        }
        List<Double> sortedLatencies;
        synchronized (latencyMillisecondsValues) {
            sortedLatencies = new ArrayList<>(latencyMillisecondsValues);
        }
        sortedLatencies.sort(Double::compareTo);
        int index = (int) Math.ceil(percentile * sortedLatencies.size()) - 1;
        int boundedIndex = Math.max(0, Math.min(sortedLatencies.size() - 1, index));
        return sortedLatencies.get(boundedIndex);
    }
}
