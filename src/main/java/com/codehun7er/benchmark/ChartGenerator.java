package com.codehun7er.benchmark;

import com.codehun7er.node.replication.ReplicationMode;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.style.Styler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ChartGenerator {
    public void generateCharts(Path benchmarkDirectoryPath, List<BenchmarkResult> benchmarkResults) throws IOException {
        Files.createDirectories(benchmarkDirectoryPath);
        generateThroughputVsRfChart(benchmarkDirectoryPath.resolve("throughput_vs_rf_write_heavy.png"), benchmarkResults, 0.8);
        generateThroughputVsRfChart(benchmarkDirectoryPath.resolve("throughput_vs_rf_read_heavy.png"), benchmarkResults, 0.2);
        generateP95VsRfChart(benchmarkDirectoryPath.resolve("p95_vs_rf_write_heavy.png"), benchmarkResults, 0.8);
        generateModeComparisonChart(benchmarkDirectoryPath.resolve("mode_comparison_rf3.png"), benchmarkResults);
    }

    private void generateThroughputVsRfChart(Path outputPath, List<BenchmarkResult> benchmarkResults, double putRatio) throws IOException {
        CategoryChart chart = new CategoryChartBuilder()
                .width(900)
                .height(600)
                .title("Throughput vs RF putRatio=" + putRatio)
                .xAxisTitle("RF")
                .yAxisTitle("Throughput ops/sec")
                .build();
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        addSeriesForMode(chart, benchmarkResults, putRatio, ReplicationMode.SYNC, true);
        addSeriesForMode(chart, benchmarkResults, putRatio, ReplicationMode.ASYNC, true);
        BitmapEncoder.saveBitmap(chart, outputPath.toString(), BitmapEncoder.BitmapFormat.PNG);
    }

    private void generateP95VsRfChart(Path outputPath, List<BenchmarkResult> benchmarkResults, double putRatio) throws IOException {
        CategoryChart chart = new CategoryChartBuilder()
                .width(900)
                .height(600)
                .title("P95 latency vs RF putRatio=" + putRatio)
                .xAxisTitle("RF")
                .yAxisTitle("P95 ms")
                .build();
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        addSeriesForMode(chart, benchmarkResults, putRatio, ReplicationMode.SYNC, false);
        addSeriesForMode(chart, benchmarkResults, putRatio, ReplicationMode.ASYNC, false);
        BitmapEncoder.saveBitmap(chart, outputPath.toString(), BitmapEncoder.BitmapFormat.PNG);
    }

    private void generateModeComparisonChart(Path outputPath, List<BenchmarkResult> benchmarkResults) throws IOException {
        CategoryChart chart = new CategoryChartBuilder()
                .width(900)
                .height(600)
                .title("RF=3 mode comparison by putRatio")
                .xAxisTitle("Mode")
                .yAxisTitle("Throughput ops/sec")
                .build();

        List<BenchmarkResult> rfThreeResults = benchmarkResults.stream()
                .filter(benchmarkResult -> benchmarkResult.replicationFactor() == 3)
                .collect(Collectors.toList());

        List<String> categories = List.of("async-0.8", "semi-sync-0.8", "sync-0.8", "async-0.2", "semi-sync-0.2", "sync-0.2");
        List<Double> values = new ArrayList<>();
        for (String category : categories) {
            String[] parts = category.split("-");
            double putRatio = Double.parseDouble(parts[parts.length - 1]);
            ReplicationMode mode = switch (parts[0] + (parts.length > 2 ? "-" + parts[1] : "")) {
                case "semi-sync" -> ReplicationMode.SEMI_SYNC;
                case "sync" -> ReplicationMode.SYNC;
                default -> ReplicationMode.ASYNC;
            };
            double throughputValue = rfThreeResults.stream()
                    .filter(benchmarkResult -> benchmarkResult.replicationMode() == mode)
                    .filter(benchmarkResult -> Math.abs(benchmarkResult.putRatio() - putRatio) < 0.001)
                    .mapToDouble(BenchmarkResult::throughputOperationsPerSecond)
                    .findFirst()
                    .orElse(0.0);
            values.add(throughputValue);
        }
        chart.addSeries("throughput", categories, values);
        BitmapEncoder.saveBitmap(chart, outputPath.toString(), BitmapEncoder.BitmapFormat.PNG);
    }

    private void addSeriesForMode(CategoryChart chart, List<BenchmarkResult> benchmarkResults, double putRatio, ReplicationMode replicationMode, boolean throughput) {
        List<BenchmarkResult> filteredResults = benchmarkResults.stream()
                .filter(benchmarkResult -> benchmarkResult.replicationMode() == replicationMode)
                .filter(benchmarkResult -> Math.abs(benchmarkResult.putRatio() - putRatio) < 0.001)
                .filter(benchmarkResult -> benchmarkResult.replicationFactor() <= 3)
                .sorted(Comparator.comparingInt(BenchmarkResult::replicationFactor))
                .collect(Collectors.toList());

        List<Integer> rfValues = filteredResults.stream().map(BenchmarkResult::replicationFactor).collect(Collectors.toList());
        List<Double> metricValues = filteredResults.stream()
                .map(result -> throughput ? result.throughputOperationsPerSecond() : result.p95Milliseconds())
                .collect(Collectors.toList());

        chart.addSeries(replicationMode.name().toLowerCase(), rfValues, metricValues);
    }
}
