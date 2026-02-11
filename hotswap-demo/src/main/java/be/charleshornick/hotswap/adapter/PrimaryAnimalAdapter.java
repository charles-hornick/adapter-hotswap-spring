package be.charleshornick.hotswap.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component("primaryAdapter")
public class PrimaryAnimalAdapter implements AnimalPort {

    private static final Logger log = LoggerFactory.getLogger(PrimaryAnimalAdapter.class);

    private final RestClient restClient;

    public PrimaryAnimalAdapter(
            @Value("${adapter.primary.url:http://primary-service:8081}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public String getAnimal() {
        log.info("Calling primary adapter at primary-service");
        return restClient.get()
                .uri("/animal")
                .retrieve()
                .body(String.class);
    }

    @Override
    public String name() {
        return "primary";
    }
}
