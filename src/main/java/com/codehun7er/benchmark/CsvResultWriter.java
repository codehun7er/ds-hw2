package com.codehun7er.benchmark;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvResultWriter {
    private static final String CSV_HEADER = "replicationMode,rf,k,threads,putRatio,totalOps,throughputOpsSec,avgMs,p50Ms,p75Ms,p95Ms,p99Ms";

    public void writeResults(Path filePath, List<BenchmarkResult> benchmarkResults) throws IOException {
        Files.createDirectories(filePath.getParent());
        List<String> csvLines = new ArrayList<>();
        csvLines.add(CSV_HEADER);
        for (BenchmarkResult benchmarkResult : benchmarkResults) {
            csvLines.add(benchmarkResult.toCsvLine());
        }
        Files.write(filePath, csvLines, StandardCharsets.UTF_8);
    }
}
