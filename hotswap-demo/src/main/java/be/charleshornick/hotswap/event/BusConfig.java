package be.charleshornick.hotswap.event;

import org.springframework.cloud.bus.jackson.RemoteApplicationEventScan;
import org.springframework.context.annotation.Configuration;

/**
 * Tells Spring Cloud Bus to scan this package for custom RemoteApplicationEvent subclasses.
 * Without this, AdapterSwitchEvent won't be serialized/deserialized over the bus.
 */
@Configuration
@RemoteApplicationEventScan(basePackageClasses = AdapterSwitchEvent.class)
public class BusConfig {
}
