package be.charleshornick.hotswap.event;

import be.charleshornick.hotswap.config.AdapterConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens for AdapterSwitchEvent from Spring Cloud Bus.
 * This fires on ALL instances — including the one that originally published the event.
 */
@Component
public class AdapterSwitchListener {

    private static final Logger log = LoggerFactory.getLogger(AdapterSwitchListener.class);

    private final AdapterConfig adapterConfig;

    public AdapterSwitchListener(AdapterConfig adapterConfig) {
        this.adapterConfig = adapterConfig;
    }

    @EventListener
    public void onAdapterSwitch(AdapterSwitchEvent event) {
        log.warn("EVENT RECEIVED: Switch to '{}' (from origin: {})",
                event.getTargetAdapter(), event.getOriginService());
        adapterConfig.switchTo(event.getTargetAdapter());
    }
}
