package be.charleshornick.hotswap.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component("fallbackAdapter")
public class FallbackAnimalAdapter implements AnimalPort {

    private static final Logger log = LoggerFactory.getLogger(FallbackAnimalAdapter.class);

    private final RestClient restClient;

    public FallbackAnimalAdapter(
            @Value("${adapter.fallback.url:http://fallback-service:8082}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public String getAnimal() {
        log.info("Calling fallback adapter at fallback-service");
        return restClient.get()
                .uri("/animal")
                .retrieve()
                .body(String.class);
    }

    @Override
    public String name() {
        return "fallback";
    }
}
