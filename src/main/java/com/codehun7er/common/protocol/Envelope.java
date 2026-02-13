package com.codehun7er.common.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.LinkedHashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Envelope {
    private String requestId;
    private String clientId;
    private MessageType type;
    private String operationId;
    private String originNodeId;
    private String operationType;
    private String key;
    private String value;
    private StatusCode status;
    private ErrorCode errorCode;
    private String errorMessage;
    private String leaderNodeId;
    private String sourceNodeId;
    private ClusterUpdatePayload clusterUpdatePayload;
    private Map<String, String> dumpData;

    public static Envelope okResponse(String requestId) {
        Envelope envelope = new Envelope();
        envelope.setRequestId(requestId);
        envelope.setStatus(StatusCode.OK);
        return envelope;
    }

    public static Envelope errorResponse(String requestId, ErrorCode errorCode, String errorMessage) {
        Envelope envelope = new Envelope();
        envelope.setRequestId(requestId);
        envelope.setStatus(StatusCode.ERROR);
        envelope.setErrorCode(errorCode);
        envelope.setErrorMessage(errorMessage);
        return envelope;
    }

    public static Envelope dumpResponse(String requestId, Map<String, String> dataByKey) {
        Envelope envelope = okResponse(requestId);
        envelope.setDumpData(new LinkedHashMap<>(dataByKey));
        return envelope;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public String getOriginNodeId() {
        return originNodeId;
    }

    public void setOriginNodeId(String originNodeId) {
        this.originNodeId = originNodeId;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public StatusCode getStatus() {
        return status;
    }

    public void setStatus(StatusCode status) {
        this.status = status;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getLeaderNodeId() {
        return leaderNodeId;
    }

    public void setLeaderNodeId(String leaderNodeId) {
        this.leaderNodeId = leaderNodeId;
    }

    public String getSourceNodeId() {
        return sourceNodeId;
    }

    public void setSourceNodeId(String sourceNodeId) {
        this.sourceNodeId = sourceNodeId;
    }

    public ClusterUpdatePayload getClusterUpdatePayload() {
        return clusterUpdatePayload;
    }

    public void setClusterUpdatePayload(ClusterUpdatePayload clusterUpdatePayload) {
        this.clusterUpdatePayload = clusterUpdatePayload;
    }

    public Map<String, String> getDumpData() {
        return dumpData;
    }

    public void setDumpData(Map<String, String> dumpData) {
        this.dumpData = dumpData;
    }
}
