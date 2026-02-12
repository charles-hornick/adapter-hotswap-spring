package be.charleshornick.hotswap.event;

import org.springframework.cloud.bus.event.RemoteApplicationEvent;

/**
 * Custom Spring Cloud Bus event.
 * When one instance detects a primary adapter failure, it publishes this event.
 * Spring Cloud Bus broadcasts it via RabbitMQ to ALL instances.
 * Each instance receives it and switches its adapter BEFORE encountering the failure.
 * <p>
 * This is eventual consistency applied to infrastructure.
 */
public class AdapterSwitchEvent extends RemoteApplicationEvent {

    private final String targetAdapter;

    public AdapterSwitchEvent(final Object source,
                              final String originService,
                              final String destinationService,
                              final String targetAdapter) {
        super(source != null ? source : new Object(), originService, () -> destinationService != null ? destinationService : "**");
        this.targetAdapter = targetAdapter;
    }

    public String getTargetAdapter() {
        return targetAdapter;
    }
}
