package org.eclipse.edc.datagora.catalog.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class DatagoraTargetNodeEntry {
    private String id;
    private String did;
    @JsonProperty("protocol_url")
    private String protocolUrl;
    @JsonProperty("supported_protocols")
    private List<String> supportedProtocols;
    @JsonProperty("connector_id")
    private String connectorId;
    @JsonProperty("connector_name")
    private String connectorName;
    @JsonProperty("source_type")
    private String sourceType;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDid() {
        return did;
    }

    public void setDid(String did) {
        this.did = did;
    }

    public String getProtocolUrl() {
        return protocolUrl;
    }

    public void setProtocolUrl(String protocolUrl) {
        this.protocolUrl = protocolUrl;
    }

    public List<String> getSupportedProtocols() {
        return supportedProtocols;
    }

    public void setSupportedProtocols(List<String> supportedProtocols) {
        this.supportedProtocols = supportedProtocols;
    }

    public String getConnectorId() {
        return connectorId;
    }

    public void setConnectorId(String connectorId) {
        this.connectorId = connectorId;
    }

    public String getConnectorName() {
        return connectorName;
    }

    public void setConnectorName(String connectorName) {
        this.connectorName = connectorName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}
