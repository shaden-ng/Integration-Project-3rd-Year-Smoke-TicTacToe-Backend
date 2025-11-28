package be.kdg.tictactoeservice.service;

import be.kdg.tictactoeservice.api.dto.AiPlayerRequest;
import be.kdg.tictactoeservice.api.dto.AiPlayerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiPlayerServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(AiPlayerServiceClient.class);

    private final RestTemplate restTemplate;
    private final String aiServiceUrl;

    public AiPlayerServiceClient(
            RestTemplate restTemplate,
            @Value("${ai.service.url}") String aiServiceUrl) {
        this.restTemplate = restTemplate;
        this.aiServiceUrl = aiServiceUrl;
    }

    public AiPlayerResponse getAiMove(AiPlayerRequest request) {
        String url = aiServiceUrl + "/ai-player/move";

        logger.info("Requesting AI move from: {}", url);
        logger.debug("Request body: {}", request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AiPlayerRequest> entity = new HttpEntity<>(request, headers);

        try {
            AiPlayerResponse response = restTemplate.postForObject(
                    url,
                    entity,
                    AiPlayerResponse.class
            );

            if (response != null) {
                logger.info("Received AI move: row={}, col={}, status={}",
                        response.row(), response.col(), response.gameStatus());
            }

            return response;
        } catch (Exception e) {
            logger.error("Error calling AI service: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get AI move: " + e.getMessage(), e);
        }
    }
}