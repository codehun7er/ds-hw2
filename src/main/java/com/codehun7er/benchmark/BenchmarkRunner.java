package com.codehun7er.benchmark;

import com.codehun7er.cli.commands.ClusterBroadcastService;
import com.codehun7er.cli.state.ControllerClusterState;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.node.replication.ReplicationMode;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BenchmarkRunner {
    private final ControllerClusterState controllerClusterState;
    private final ClusterBroadcastService clusterBroadcastService;
    private final WorkloadGenerator workloadGenerator;
    private final CsvResultWriter csvResultWriter;
    private final ChartGenerator chartGenerator;

    public BenchmarkRunner(ControllerClusterState controllerClusterState, ClusterBroadcastService clusterBroadcastService) {
        this.controllerClusterState = controllerClusterState;
        this.clusterBroadcastService = clusterBroadcastService;
        this.workloadGenerator = new WorkloadGenerator();
        this.csvResultWriter = new CsvResultWriter();
        this.chartGenerator = new ChartGenerator();
    }

    public List<BenchmarkResult> runMandatoryBenchmarks() throws IOException {
        int threads = 16;
        int totalOperations = 4000;
        List<BenchmarkScenario> benchmarkScenarios = new ArrayList<>();

        for (ReplicationMode mode : List.of(ReplicationMode.SYNC, ReplicationMode.ASYNC)) {
            for (int replicationFactor : List.of(1, 2, 3)) {
                for (double putRatio : List.of(0.8, 0.2)) {
                    benchmarkScenarios.add(new BenchmarkScenario(mode, replicationFactor, 1, threads, putRatio, totalOperations));
                }
            }
        }

        for (ReplicationMode mode : List.of(ReplicationMode.ASYNC, ReplicationMode.SEMI_SYNC, ReplicationMode.SYNC)) {
            for (double putRatio : List.of(0.8, 0.2)) {
                benchmarkScenarios.add(new BenchmarkScenario(mode, 3, 1, threads, putRatio, totalOperations));
            }
        }

        List<BenchmarkResult> benchmarkResults = new ArrayList<>();
        for (BenchmarkScenario benchmarkScenario : benchmarkScenarios) {
            applyScenarioToClusterConfig(benchmarkScenario);
            Map<String, NodeEndpoint> nodesById = controllerClusterState.getNodesByIdSnapshot();
            NodeEndpoint leaderEndpoint = controllerClusterState.getNodeEndpoint(controllerClusterState.getLeaderNodeId());
            benchmarkResults.add(workloadGenerator.runScenario(benchmarkScenario, leaderEndpoint, new ArrayList<>(nodesById.values())));
        }

        Path benchmarkDirectoryPath = Path.of("benchmarks");
        csvResultWriter.writeResults(benchmarkDirectoryPath.resolve("results.csv"), benchmarkResults);
        chartGenerator.generateCharts(benchmarkDirectoryPath, benchmarkResults);
        return benchmarkResults;
    }

    private void applyScenarioToClusterConfig(BenchmarkScenario benchmarkScenario) {
        controllerClusterState.setReplicationMode(benchmarkScenario.replicationMode());
        controllerClusterState.setReplicationFactor(benchmarkScenario.replicationFactor());
        if (benchmarkScenario.replicationMode() == ReplicationMode.SEMI_SYNC) {
            controllerClusterState.setSemiSyncAcknowledgements(benchmarkScenario.semiSyncAcknowledgements());
        }
        controllerClusterState.setReplicationDelay(0, 0);
        clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        try {
            Thread.sleep(100);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
