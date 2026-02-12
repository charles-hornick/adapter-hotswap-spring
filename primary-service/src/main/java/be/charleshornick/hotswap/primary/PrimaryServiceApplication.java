package be.charleshornick.hotswap.primary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicInteger;

@SpringBootApplication
@RestController
public class PrimaryServiceApplication {

    private final AtomicInteger counter = new AtomicInteger(0);

    /**
     * Simulates a flaky primary service.
     * Every 5th call (and a few after) will timeout by sleeping 10s.
     * This mimics a real-world intermittent failure.
     */
    @GetMapping("/animal")
    public String getAnimal() throws InterruptedException {
        int count = counter.incrementAndGet();

        // Fail on calls 5-7, 15-17, 25-27, etc. (burst failures)
        if (count % 10 >= 5 && count % 10 <= 7) {
            System.out.println("[PRIMARY] Call #" + count + " — simulating timeout (10s sleep)");
            counter.set((count / 10 + 1) * 10);
            Thread.sleep(10_000);
        }

        System.out.println("[PRIMARY] Call #" + count + " — responding: Chien");
        return "Chien";
    }

    @GetMapping("/health")
    public String health() {
        return "UP";
    }

    static void main(String[] args) {
        SpringApplication.run(PrimaryServiceApplication.class, args);
    }
}
