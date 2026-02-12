package be.charleshornick.hotswap;

import be.charleshornick.hotswap.config.AdapterConfig;
import be.charleshornick.hotswap.service.AnimalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@EnableScheduling
@RestController
public class HotswapDemoApplication {

    private static final Logger LOG = LoggerFactory.getLogger(HotswapDemoApplication.class);

    private final AnimalService animalService;
    private final AdapterConfig adapterConfig;

    public HotswapDemoApplication(AnimalService animalService, AdapterConfig adapterConfig) {
        this.animalService = animalService;
        this.adapterConfig = adapterConfig;
    }

    @GetMapping("/animal")
    public String getAnimal() {
        return animalService.getAnimal();
    }

    @GetMapping("/status")
    public String status() {
        return "Active adapter: " + adapterConfig.getActiveAdapterName();
    }

    /**
     * Demo runner: calls the service every 2 seconds to demonstrate the hot-swap in action.
     * In production, this would be triggered by real HTTP traffic.
     */
    @Bean
    @ConditionalOnProperty(name = "demo.runner.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner demoRunner(AnimalService animalService) {
        return _ -> Thread.ofVirtual().name("demo-runner").start(() -> {
                // Wait for services to be ready
                sleep(5000);
                LOG.info("=== HOTSWAP DEMO STARTED ===");
                LOG.info("Calling /animal every 2 seconds...");
                LOG.info("Watch for adapter switches in the logs.\n");

                for (int i = 1; i <= 30; i++) {
                    LOG.info("--- Call #{} (active: {}) ---", i, adapterConfig.getActiveAdapterName());
                    try {
                        String result = animalService.getAnimal();
                        LOG.info(">>> Result: {}\n", result);
                    } catch (Exception e) {
                        LOG.error(">>> Error: {}\n", e.getMessage());
                    }
                    sleep(2000);
                }

                LOG.info("=== DEMO COMPLETE ===");
            });
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void main(String[] args) {
        SpringApplication.run(HotswapDemoApplication.class, args);
    }
}
