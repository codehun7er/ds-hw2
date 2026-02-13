package com.codehun7er.cli.commands;

import com.codehun7er.benchmark.BenchmarkResult;
import com.codehun7er.benchmark.BenchmarkRunner;
import com.codehun7er.cli.state.ControllerClusterState;
import com.codehun7er.common.net.TcpRequestClient;
import com.codehun7er.common.protocol.Envelope;
import com.codehun7er.common.protocol.ErrorCode;
import com.codehun7er.common.protocol.MessageType;
import com.codehun7er.common.protocol.NodeEndpoint;
import com.codehun7er.common.protocol.StatusCode;
import com.codehun7er.node.replication.ReplicationMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommandExecutor {
    private final ControllerClusterState controllerClusterState;
    private final ClusterBroadcastService clusterBroadcastService;
    private final TcpRequestClient tcpRequestClient;
    private final BenchmarkRunner benchmarkRunner;

    public CommandExecutor(ControllerClusterState controllerClusterState, ClusterBroadcastService clusterBroadcastService) {
        this.controllerClusterState = controllerClusterState;
        this.clusterBroadcastService = clusterBroadcastService;
        this.tcpRequestClient = new TcpRequestClient(1500);
        this.benchmarkRunner = new BenchmarkRunner(controllerClusterState, clusterBroadcastService);
    }

    public String execute(ParsedCommand parsedCommand) {
        if (parsedCommand.isEmpty()) {
            return "";
        }
        try {
            return switch (parsedCommand.getCommandName()) {
                case "help" -> helpMessage();
                case "addNode" -> handleAddNode(parsedCommand);
                case "removeNode" -> handleRemoveNode(parsedCommand);
                case "listNodes" -> handleListNodes();
                case "setLeader" -> handleSetLeader(parsedCommand);
                case "setReplication" -> handleSetReplication(parsedCommand);
                case "setRF" -> handleSetReplicationFactor(parsedCommand);
                case "setSemiSyncAcks" -> handleSetSemiSyncAcks(parsedCommand);
                case "setReplicationDelayMs" -> handleSetReplicationDelay(parsedCommand);
                case "put" -> handlePut(parsedCommand);
                case "get" -> handleGet(parsedCommand);
                case "dump" -> handleDump(parsedCommand);
                case "benchmark" -> handleBenchmark(parsedCommand);
                case "exit", "quit" -> "exit";
                default -> "Unknown command. Use 'help'";
            };
        } catch (Exception exception) {
            return "ERROR: " + exception.getMessage();
        }
    }

    private String helpMessage() {
        return String.join(
                System.lineSeparator(),
                "Commands:",
                "addNode <nodeId> <host> <port>",
                "removeNode <nodeId>",
                "listNodes",
                "setLeader <nodeId>",
                "setReplication async|semi-sync|sync",
                "setRF <int>",
                "setSemiSyncAcks <int>",
                "setReplicationDelayMs <min> <max>",
                "put <key> <value> [--target <nodeId>] [--client <clientId>]",
                "get <key> [--target <nodeId>] [--client <clientId>]",
                "dump [--target <nodeId>]",
                "benchmark run",
                "exit"
        );
    }

    private String handleAddNode(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 3);
        String nodeId = parsedCommand.getPositionalArguments().get(0);
        String host = parsedCommand.getPositionalArguments().get(1);
        int port = Integer.parseInt(parsedCommand.getPositionalArguments().get(2));
        controllerClusterState.addNode(nodeId, host, port);
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleRemoveNode(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 1);
        controllerClusterState.removeNode(parsedCommand.getPositionalArguments().get(0));
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleListNodes() {
        Map<String, NodeEndpoint> nodesById = controllerClusterState.getNodesByIdSnapshot();
        if (nodesById.isEmpty()) {
            return "No nodes";
        }
        List<String> lines = new ArrayList<>();
        String leaderNodeId = controllerClusterState.getLeaderNodeId();
        for (NodeEndpoint nodeEndpoint : nodesById.values()) {
            String role = nodeEndpoint.getNodeId().equals(leaderNodeId) ? "leader" : "follower";
            lines.add(nodeEndpoint.getNodeId() + " " + nodeEndpoint.getHost() + ":" + nodeEndpoint.getPort() + " " + role);
        }
        return String.join(System.lineSeparator(), lines);
    }

    private String handleSetLeader(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 1);
        controllerClusterState.setLeader(parsedCommand.getPositionalArguments().get(0));
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleSetReplication(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 1);
        ReplicationMode replicationMode = ReplicationMode.fromCliValue(parsedCommand.getPositionalArguments().get(0));
        controllerClusterState.setReplicationMode(replicationMode);
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleSetReplicationFactor(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 1);
        controllerClusterState.setReplicationFactor(Integer.parseInt(parsedCommand.getPositionalArguments().get(0)));
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleSetSemiSyncAcks(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 1);
        controllerClusterState.setSemiSyncAcknowledgements(Integer.parseInt(parsedCommand.getPositionalArguments().get(0)));
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handleSetReplicationDelay(ParsedCommand parsedCommand) {
        ensurePositionalArgumentCount(parsedCommand, 2);
        int minimumDelayMilliseconds = Integer.parseInt(parsedCommand.getPositionalArguments().get(0));
        int maximumDelayMilliseconds = Integer.parseInt(parsedCommand.getPositionalArguments().get(1));
        controllerClusterState.setReplicationDelay(minimumDelayMilliseconds, maximumDelayMilliseconds);
        List<String> failedNodeIds = clusterBroadcastService.broadcastClusterUpdate(controllerClusterState);
        return failedNodeIds.isEmpty() ? "OK" : "OK with unreachable nodes: " + failedNodeIds;
    }

    private String handlePut(ParsedCommand parsedCommand) throws IOException {
        ensurePositionalArgumentCount(parsedCommand, 2);
        String key = parsedCommand.getPositionalArguments().get(0);
        String value = parsedCommand.getPositionalArguments().get(1);
        NodeEndpoint targetEndpoint = resolveTargetEndpoint(parsedCommand, true);

        Envelope requestEnvelope = new Envelope();
        requestEnvelope.setRequestId(UUID.randomUUID().toString());
        requestEnvelope.setClientId(parsedCommand.getOptionValueByName().getOrDefault("client", "cli"));
        requestEnvelope.setType(MessageType.CLIENT_PUT);
        requestEnvelope.setKey(key);
        requestEnvelope.setValue(value);

        Envelope responseEnvelope = tcpRequestClient.sendRequest(targetEndpoint, requestEnvelope);
        return formatResponse(responseEnvelope);
    }

    private String handleGet(ParsedCommand parsedCommand) throws IOException {
        ensurePositionalArgumentCount(parsedCommand, 1);
        String key = parsedCommand.getPositionalArguments().get(0);
        NodeEndpoint targetEndpoint = resolveTargetEndpoint(parsedCommand, false);

        Envelope requestEnvelope = new Envelope();
        requestEnvelope.setRequestId(UUID.randomUUID().toString());
        requestEnvelope.setClientId(parsedCommand.getOptionValueByName().getOrDefault("client", "cli"));
        requestEnvelope.setType(MessageType.CLIENT_GET);
        requestEnvelope.setKey(key);

        Envelope responseEnvelope = tcpRequestClient.sendRequest(targetEndpoint, requestEnvelope);
        if (responseEnvelope != null && responseEnvelope.getStatus() == StatusCode.OK) {
            return "OK value=" + responseEnvelope.getValue();
        }
        return formatResponse(responseEnvelope);
    }

    private String handleDump(ParsedCommand parsedCommand) throws IOException {
        NodeEndpoint targetEndpoint = resolveTargetEndpoint(parsedCommand, false);

        Envelope requestEnvelope = new Envelope();
        requestEnvelope.setRequestId(UUID.randomUUID().toString());
        requestEnvelope.setClientId("cli");
        requestEnvelope.setType(MessageType.CLIENT_DUMP);

        Envelope responseEnvelope = tcpRequestClient.sendRequest(targetEndpoint, requestEnvelope);
        if (responseEnvelope != null && responseEnvelope.getStatus() == StatusCode.OK) {
            return "OK dump=" + responseEnvelope.getDumpData();
        }
        return formatResponse(responseEnvelope);
    }

    private String handleBenchmark(ParsedCommand parsedCommand) throws IOException {
        if (parsedCommand.getPositionalArguments().isEmpty() || !"run".equals(parsedCommand.getPositionalArguments().get(0))) {
            throw new IllegalArgumentException("Usage: benchmark run");
        }
        List<BenchmarkResult> benchmarkResults = benchmarkRunner.runMandatoryBenchmarks();
        return "Benchmark completed. Scenarios=" + benchmarkResults.size() + " results=benchmarks/results.csv";
    }

    private NodeEndpoint resolveTargetEndpoint(ParsedCommand parsedCommand, boolean preferLeaderForWrite) {
        String targetNodeId = parsedCommand.getOptionValueByName().get("target");
        if (targetNodeId != null) {
            NodeEndpoint explicitTargetEndpoint = controllerClusterState.getNodeEndpoint(targetNodeId);
            if (explicitTargetEndpoint == null) {
                throw new IllegalArgumentException("Unknown target node: " + targetNodeId);
            }
            return explicitTargetEndpoint;
        }

        if (preferLeaderForWrite) {
            String leaderNodeId = controllerClusterState.getLeaderNodeId();
            NodeEndpoint leaderEndpoint = leaderNodeId == null ? null : controllerClusterState.getNodeEndpoint(leaderNodeId);
            if (leaderEndpoint != null) {
                return leaderEndpoint;
            }
        }

        Map<String, NodeEndpoint> nodesById = controllerClusterState.getNodesByIdSnapshot();
        if (nodesById.isEmpty()) {
            throw new IllegalArgumentException("No nodes configured");
        }
        return nodesById.values().iterator().next();
    }

    private String formatResponse(Envelope responseEnvelope) {
        if (responseEnvelope == null) {
            return "ERROR: empty response";
        }
        if (responseEnvelope.getStatus() == StatusCode.OK) {
            return "OK";
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("ERROR ").append(responseEnvelope.getErrorCode());
        if (responseEnvelope.getErrorMessage() != null) {
            stringBuilder.append(" message=").append(responseEnvelope.getErrorMessage());
        }
        if (responseEnvelope.getErrorCode() == ErrorCode.NOT_LEADER && responseEnvelope.getLeaderNodeId() != null) {
            stringBuilder.append(" leaderNodeId=").append(responseEnvelope.getLeaderNodeId());
        }
        return stringBuilder.toString();
    }

    private void ensurePositionalArgumentCount(ParsedCommand parsedCommand, int requiredCount) {
        if (parsedCommand.getPositionalArguments().size() < requiredCount) {
            throw new IllegalArgumentException("Not enough arguments for command: " + parsedCommand.getCommandName());
        }
    }
}
