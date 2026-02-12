package be.charleshornick.hotswap.health;

import be.charleshornick.hotswap.config.AdapterConfig;
import be.charleshornick.hotswap.event.AdapterSwitchEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.bus.BusProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Scheduled health checker for the primary adapter's upstream service.
 * When the primary is down, we're on fallback. This checker detects recovery
 * and broadcasts a switch-back event via Spring Cloud Bus.
 */
@Component
public class PrimaryHealthChecker {

    private static final Logger LOG = LoggerFactory.getLogger(PrimaryHealthChecker.class);

    private final AdapterConfig adapterConfig;
    private final ApplicationEventPublisher publisher;
    private final BusProperties busProperties;
    private final RestClient restClient;

    public PrimaryHealthChecker(final AdapterConfig adapterConfig,
                                final ApplicationEventPublisher publisher,
                                final BusProperties busProperties,
                                @Value("${adapter.primary.url:http://primary-service:8081}") final String primaryUrl) {
        this.adapterConfig = adapterConfig;
        this.publisher = publisher;
        this.busProperties = busProperties;
        this.restClient = RestClient.builder()
                .baseUrl(primaryUrl)
                .build();
    }

    @Scheduled(fixedDelayString = "${health.check.interval:5000}")
    public void checkPrimaryHealth() {
        // Only check if we're currently on fallback
        if ("primary".equals(adapterConfig.getActiveAdapterName())) {
            return;
        }

        try {
            final var response = restClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(String.class);

            if ("UP".equals(response)) {
                LOG.warn("HEALTHCHECK: Primary adapter responding again — broadcasting switch to primary");
                publisher.publishEvent(new AdapterSwitchEvent(
                        this,
                        busProperties.getId(),
                        "**",   // broadcast to all instances
                        "primary"
                ));
            }
        } catch (final Exception e) {
            LOG.debug("HEALTHCHECK: Primary still down — {}", e.getMessage());
        }
    }
}
