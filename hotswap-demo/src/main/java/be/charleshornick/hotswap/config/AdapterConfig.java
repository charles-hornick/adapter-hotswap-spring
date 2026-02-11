package be.charleshornick.hotswap.config;

import be.charleshornick.hotswap.adapter.AnimalPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Central registry that holds the currently active adapter.
 * Thread-safe via AtomicReference — multiple threads can read the active adapter
 * while a bus event triggers a swap on another thread.
 */
@Component
public class AdapterConfig {

    private static final Logger log = LoggerFactory.getLogger(AdapterConfig.class);

    private final Map<String, AnimalPort> adapters;
    private final AtomicReference<AnimalPort> activeAdapter;

    public AdapterConfig(
            @Qualifier("primaryAdapter") AnimalPort primary,
            @Qualifier("fallbackAdapter") AnimalPort fallback) {
        this.adapters = Map.of(
                "primary", primary,
                "fallback", fallback
        );
        this.activeAdapter = new AtomicReference<>(primary);
        log.info("AdapterConfig initialized — active adapter: primary");
    }

    public AnimalPort getActiveAdapter() {
        return activeAdapter.get();
    }

    public String getActiveAdapterName() {
        return activeAdapter.get().name();
    }

    /**
     * Switches the active adapter. Returns true if the switch actually happened
     * (i.e., the target was different from current).
     */
    public boolean switchTo(String adapterName) {
        AnimalPort target = adapters.get(adapterName);
        if (target == null) {
            log.warn("Unknown adapter name: {}", adapterName);
            return false;
        }

        AnimalPort previous = activeAdapter.getAndSet(target);
        if (previous.name().equals(adapterName)) {
            log.debug("Adapter already set to '{}', no switch needed", adapterName);
            return false;
        }

        log.warn("EVENT: Switching adapter from '{}' to '{}'", previous.name(), adapterName);
        return true;
    }
}
