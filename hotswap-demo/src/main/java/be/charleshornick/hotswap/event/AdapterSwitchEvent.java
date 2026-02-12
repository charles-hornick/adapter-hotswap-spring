package be.charleshornick.hotswap.event;

import org.springframework.cloud.bus.event.Destination;
import org.springframework.cloud.bus.event.RemoteApplicationEvent;

/**
 * Custom Spring Cloud Bus event.
 * When one instance detects a primary adapter failure, it publishes this event.
 * Spring Cloud Bus broadcasts it via RabbitMQ to ALL instances.
 * Each instance receives it and switches its adapter BEFORE encountering the failure.
 *
 * This is eventual consistency applied to infrastructure.
 */
public class AdapterSwitchEvent extends RemoteApplicationEvent {

    private String targetAdapter;

    protected AdapterSwitchEvent() {
        super(new Object(), "unknown", () -> "**");
    }

    public AdapterSwitchEvent(Object source, String originService, String destinationService,
                               String targetAdapter) {
        super(source != null ? source : new Object(), originService, () -> destinationService != null ? destinationService : "**");
        this.targetAdapter = targetAdapter;
    }

    public String getTargetAdapter() {
        return targetAdapter;
    }

    public void setTargetAdapter(String targetAdapter) {
        this.targetAdapter = targetAdapter;
    }
}
