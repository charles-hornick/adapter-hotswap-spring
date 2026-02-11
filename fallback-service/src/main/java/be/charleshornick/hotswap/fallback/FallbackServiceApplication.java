package be.charleshornick.hotswap.fallback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class FallbackServiceApplication {

    @GetMapping("/animal")
    public String getAnimal() {
        System.out.println("[FALLBACK] Responding: Chat");
        return "Chat";
    }

    @GetMapping("/health")
    public String health() {
        return "UP";
    }

    public static void main(String[] args) {
        SpringApplication.run(FallbackServiceApplication.class, args);
    }
}
