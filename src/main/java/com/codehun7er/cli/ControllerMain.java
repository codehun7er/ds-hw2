package com.codehun7er.cli;

import com.codehun7er.cli.commands.ClusterBroadcastService;
import com.codehun7er.cli.commands.CommandExecutor;
import com.codehun7er.cli.commands.CommandParser;
import com.codehun7er.cli.commands.ParsedCommand;
import com.codehun7er.cli.state.ControllerClusterState;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ControllerMain {
    public static void main(String[] args) throws IOException {
        ControllerClusterState controllerClusterState = new ControllerClusterState();
        ClusterBroadcastService clusterBroadcastService = new ClusterBroadcastService();
        CommandParser commandParser = new CommandParser();
        CommandExecutor commandExecutor = new CommandExecutor(controllerClusterState, clusterBroadcastService);

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            while (true) {
                String inputLine = bufferedReader.readLine();
                if (inputLine == null) {
                    break;
                }
                ParsedCommand parsedCommand = commandParser.parseLine(inputLine);
                String commandOutput = commandExecutor.execute(parsedCommand);
                if ("exit".equals(commandOutput)) {
                    break;
                }
                if (!commandOutput.isBlank()) {
                    System.out.println(commandOutput);
                }
            }
        }
    }
}
