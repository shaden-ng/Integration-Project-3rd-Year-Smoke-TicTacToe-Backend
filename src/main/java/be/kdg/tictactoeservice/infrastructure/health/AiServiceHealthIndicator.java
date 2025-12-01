package be.kdg.tictactoeservice.infrastructure.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component("aiService")
public class AiServiceHealthIndicator implements HealthIndicator {

    private final String aiServiceUrl;
    private final RestTemplate restTemplate;

    public AiServiceHealthIndicator(
            @Value("${ai.service.url}") String aiServiceUrl,
            RestTemplate restTemplate) {
        this.aiServiceUrl = aiServiceUrl;
        this.restTemplate = restTemplate;
    }

    @Override
    public Health health() {
        try {
            // ping
            restTemplate.getForEntity(aiServiceUrl + "/health", String.class);
            return Health.up()
                    .withDetail("aiService", "reachable")
                    .withDetail("url", aiServiceUrl)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("aiService", "unreachable")
                    .withDetail("url", aiServiceUrl)
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}