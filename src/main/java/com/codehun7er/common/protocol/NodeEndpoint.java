package com.codehun7er.common.protocol;

import java.util.Objects;

public class NodeEndpoint {
    private String nodeId;
    private String host;
    private int port;

    public NodeEndpoint() {
    }

    public NodeEndpoint(String nodeId, String host, int port) {
        this.nodeId = nodeId;
        this.host = host;
        this.port = port;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (!(otherObject instanceof NodeEndpoint otherEndpoint)) {
            return false;
        }
        return port == otherEndpoint.port
                && Objects.equals(nodeId, otherEndpoint.nodeId)
                && Objects.equals(host, otherEndpoint.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodeId, host, port);
    }

    @Override
    public String toString() {
        return "NodeEndpoint{" +
                "nodeId='" + nodeId + '\'' +
                ", host='" + host + '\'' +
                ", port=" + port +
                '}';
    }
}
