package com.codehun7er.node;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class NodeMain {
    public static void main(String[] args) throws IOException {
        Map<String, String> argumentByName = parseArguments(args);
        String nodeId = argumentByName.getOrDefault("nodeId", "node-1");
        String host = argumentByName.getOrDefault("host", "127.0.0.1");
        int port = Integer.parseInt(argumentByName.getOrDefault("port", "9001"));

        NodeApplication nodeApplication = new NodeApplication(nodeId, host, port);
        nodeApplication.start();

        Runtime.getRuntime().addShutdownHook(new Thread(nodeApplication::stop));
        synchronized (NodeMain.class) {
            try {
                NodeMain.class.wait();
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> argumentByName = new HashMap<>();
        for (int index = 0; index < args.length - 1; index += 2) {
            String argumentName = args[index].replace("--", "");
            String argumentValue = args[index + 1];
            argumentByName.put(argumentName, argumentValue);
        }
        return argumentByName;
    }
}
