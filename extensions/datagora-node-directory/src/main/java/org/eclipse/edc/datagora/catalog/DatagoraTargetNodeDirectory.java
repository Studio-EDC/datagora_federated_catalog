package org.eclipse.edc.datagora.catalog;

import org.eclipse.edc.crawler.spi.TargetNode;
import org.eclipse.edc.crawler.spi.TargetNodeDirectory;
import org.eclipse.edc.datagora.catalog.model.DatagoraTargetNodeEntry;
import org.eclipse.edc.spi.monitor.Monitor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DatagoraTargetNodeDirectory implements TargetNodeDirectory {
    private final DatagoraApiClient apiClient;
    private final Monitor monitor;
    private final Duration refreshTtl;
    private final Clock clock;

    private volatile Instant lastRefresh = Instant.EPOCH;
    private volatile List<TargetNode> cache = List.of();

    public DatagoraTargetNodeDirectory(
            DatagoraApiClient apiClient,
            Monitor monitor,
            Duration refreshTtl,
            Clock clock
    ) {
        this.apiClient = apiClient;
        this.monitor = monitor;
        this.refreshTtl = refreshTtl;
        this.clock = clock;
    }

    @Override
    public synchronized List<TargetNode> getAll() {
        if (isCacheFresh()) {
            return cache;
        }

        var response = apiClient.fetchTargetNodes();
        var nodes = new ArrayList<TargetNode>();
        for (var item : response.getItems()) {
            var node = toTargetNode(item);
            if (node != null) {
                nodes.add(node);
            }
        }

        cache = List.copyOf(nodes);
        lastRefresh = clock.instant();
        monitor.info("Loaded %s Datagora target nodes".formatted(cache.size()));
        return cache;
    }

    @Override
    public void insert(TargetNode targetNode) {
        // Datagora remains the source of truth.
    }

    private boolean isCacheFresh() {
        return !cache.isEmpty() && clock.instant().isBefore(lastRefresh.plus(refreshTtl));
    }

    private TargetNode toTargetNode(DatagoraTargetNodeEntry item) {
        if (item == null) {
            return null;
        }
        if (isBlank(item.getId()) || isBlank(item.getDid()) || isBlank(item.getProtocolUrl())) {
            monitor.warning("Skipping incomplete Datagora target node entry");
            return null;
        }

        var supportedProtocols = item.getSupportedProtocols();
        if (supportedProtocols == null || supportedProtocols.isEmpty()) {
            supportedProtocols = List.of("dataspace-protocol-http");
        }

        var name = !isBlank(item.getConnectorName()) ? item.getConnectorName() : item.getId();
        return new TargetNode(name, item.getId(), item.getProtocolUrl(), List.copyOf(supportedProtocols));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
