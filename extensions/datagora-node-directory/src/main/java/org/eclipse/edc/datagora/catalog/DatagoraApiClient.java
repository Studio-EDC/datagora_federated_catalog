package org.eclipse.edc.datagora.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.datagora.catalog.model.DatagoraTargetNodeResponse;
import org.eclipse.edc.spi.EdcException;
import org.eclipse.edc.spi.monitor.Monitor;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class DatagoraApiClient {
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Monitor monitor;
    private final String baseUrl;
    private final String apiKey;
    private final String targetNodesPath;
    private final Duration readTimeout;

    public DatagoraApiClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            Monitor monitor,
            String baseUrl,
            String apiKey,
            String targetNodesPath,
            Duration readTimeout
    ) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.monitor = monitor;
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.apiKey = apiKey;
        this.targetNodesPath = normalizePath(targetNodesPath);
        this.readTimeout = readTimeout;
    }

    public DatagoraTargetNodeResponse fetchTargetNodes() {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + targetNodesPath))
                .timeout(readTimeout)
                .header("Accept", "application/json")
                .header("x-api-key", apiKey)
                .GET()
                .build();

        try {
            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new EdcException("Datagora target-node request failed with status " + response.statusCode());
            }
            var payload = response.body();
            monitor.debug("Datagora target-node payload preview: " + preview(payload));
            return objectMapper.readValue(payload, DatagoraTargetNodeResponse.class);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EdcException("Failed to fetch Datagora target nodes", e);
        } catch (IOException e) {
            throw new EdcException("Failed to fetch Datagora target nodes", e);
        }
    }

    private String preview(String value) {
        return value == null ? "" : value.substring(0, Math.min(500, value.length()));
    }

    private String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String normalizePath(String value) {
        if (value == null || value.isBlank()) {
            return "/federated-catalog/target-nodes";
        }
        return value.startsWith("/") ? value : "/" + value;
    }
}
