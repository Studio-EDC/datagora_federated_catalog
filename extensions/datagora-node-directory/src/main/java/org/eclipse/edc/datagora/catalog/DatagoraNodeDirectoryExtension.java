package org.eclipse.edc.datagora.catalog;

import org.eclipse.edc.crawler.spi.TargetNodeDirectory;
import org.eclipse.edc.crawler.spi.TargetNodeFilter;
import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provides;
import org.eclipse.edc.runtime.metamodel.annotation.Setting;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.types.TypeManager;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

@Provides(TargetNodeDirectory.class)
@Extension(value = DatagoraNodeDirectoryExtension.NAME)
public class DatagoraNodeDirectoryExtension implements ServiceExtension {
    public static final String NAME = "Datagora Target Node Directory Extension";

    @Setting(key = "edc.datagora.catalog.base-url", description = "Base URL of the Datagora backend")
    private String baseUrl;

    @Setting(key = "edc.datagora.catalog.api-key", description = "API key used to access Datagora target nodes", defaultValue = "")
    private String apiKey;

    @Setting(key = "edc.datagora.catalog.target-nodes-path", description = "Path of the Datagora target-node endpoint", defaultValue = "/federated-catalog/target-nodes")
    private String targetNodesPath;

    @Setting(key = "edc.datagora.catalog.refresh.seconds", description = "In-memory refresh TTL for Datagora target nodes", defaultValue = "60")
    private long refreshSeconds;

    @Setting(key = "edc.datagora.catalog.connect-timeout.seconds", description = "Connect timeout for Datagora target-node requests", defaultValue = "10")
    private long connectTimeoutSeconds;

    @Setting(key = "edc.datagora.catalog.read-timeout.seconds", description = "Read timeout for Datagora target-node requests", defaultValue = "30")
    private long readTimeoutSeconds;

    @Inject
    private TypeManager typeManager;

    @Override
    public void initialize(ServiceExtensionContext context) {
        var monitor = context.getMonitor().withPrefix("DATAGORA-FC");
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Missing required setting: edc.datagora.catalog.base-url");
        }

        var httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .build();

        var apiClient = new DatagoraApiClient(
                httpClient,
                typeManager.getMapper(),
                monitor,
                baseUrl,
                apiKey,
                targetNodesPath,
                Duration.ofSeconds(readTimeoutSeconds)
        );

        var directory = new DatagoraTargetNodeDirectory(
                apiClient,
                monitor,
                Duration.ofSeconds(refreshSeconds),
                Clock.systemUTC()
        );
        context.registerService(TargetNodeDirectory.class, directory);

        var participantId = context.getSetting("edc.participant.id", "");
        TargetNodeFilter selfFilter = targetNode -> !participantId.equals(targetNode.id());
        context.registerService(TargetNodeFilter.class, selfFilter);
    }
}
