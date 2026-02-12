package be.charleshornick.hotswap.service;

import be.charleshornick.hotswap.config.AdapterConfig;
import be.charleshornick.hotswap.event.AdapterSwitchEvent;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.bus.BusProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.*;

/**
 * Domain service that fetches an animal name via the currently active adapter.
 * <p>
 * Uses Resilience4j TimeLimiter to detect timeouts.
 * On timeout: broadcasts an AdapterSwitchEvent via Spring Cloud Bus,
 * causing ALL instances to switch to fallback BEFORE they hit the same timeout.
 * <p>
 * This is the key innovation: proactive, cluster-wide adapter switching.
 */
@Service
public class AnimalService {

    private static final Logger LOG = LoggerFactory.getLogger(AnimalService.class);

    private final AdapterConfig adapterConfig;
    private final ApplicationEventPublisher publisher;
    private final BusProperties busProperties;
    private final TimeLimiter timeLimiter;
    private final ExecutorService executor;

    public AnimalService(final AdapterConfig adapterConfig,
                         final ApplicationEventPublisher publisher,
                         final BusProperties busProperties) {
        this.adapterConfig = adapterConfig;
        this.publisher = publisher;
        this.busProperties = busProperties;

        this.timeLimiter = TimeLimiter.of(
                TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(3))
                        .cancelRunningFuture(true)
                        .build()
        );

        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    public String getAnimal() {
        final var activeAdapter = adapterConfig.getActiveAdapter();

        try {
            // Wrap the adapter call with a time limiter
            final var future = executor.submit(activeAdapter::getAnimal);

            final var result = timeLimiter.executeFutureSupplier(() -> future);
            LOG.info("Response: {}", result);
            return result;

        } catch (final Exception e) {
            LOG.error("EVENT: Primary adapter timeout — broadcasting switch to fallback");

            // Broadcast to ALL instances via Spring Cloud Bus
            publisher.publishEvent(new AdapterSwitchEvent(
                    this,
                    busProperties.getId(),
                    "**",   // "**" = broadcast to all services
                    "fallback"
            ));

            // Immediate local fallback for this request
            try {
                final var fallbackResult = adapterConfig.getActiveAdapter().getAnimal();
                LOG.info("Response (after switch): {}", fallbackResult);
                return fallbackResult;
            } catch (Exception fallbackEx) {
                LOG.error("Fallback adapter also failed", fallbackEx);
                return "ERROR: All adapters failed";
            }
        }
    }
}
