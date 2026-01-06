package be.kdg.tictactoeservice.integration;

import be.kdg.tictactoeservice.api.dto.AiPlayerRequest;
import be.kdg.tictactoeservice.api.dto.AiPlayerResponse;
import be.kdg.tictactoeservice.application.AiPlayerServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiPlayerServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    private AiPlayerServiceClient aiPlayerServiceClient;

    private static final String AI_SERVICE_URL = "http://test-ai-service";
    @BeforeEach
    void setUp() {
        aiPlayerServiceClient = new AiPlayerServiceClient(restTemplate, AI_SERVICE_URL,"vb5xQf945GMGsvoof2LFlEgdYSCP7DemCE1E02lunMs");
    }

    @Test
    void getAiMove_shouldReturnValidResponse_whenServiceRespondsSuccessfully() {
        // Given
        AiPlayerRequest request = new AiPlayerRequest(
                "game-123",
                "TICTACTOE",
                List.of(
                        List.of("X", " ", " "),
                        List.of(" ", "O", " "),
                        List.of(" ", " ", " ")
                ),
                "O",
                "O"
        );

        AiPlayerResponse expectedResponse = new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",0, 1);

        when(restTemplate.postForObject(
                eq(AI_SERVICE_URL + "/ai-player/move"),
                any(HttpEntity.class),
                eq(AiPlayerResponse.class)
        )).thenReturn(expectedResponse);

        // When
        AiPlayerResponse actualResponse = aiPlayerServiceClient.getAiMove(request);

        // Then
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.row()).isEqualTo(0);
        assertThat(actualResponse.col()).isEqualTo(1);
    }

    @Test
    void getAiMove_shouldIncludeCorrectHeaders_whenMakingRequest() {
        // Given
        AiPlayerRequest request = new AiPlayerRequest(
                "game-123",
                "TICTACTOE",
                List.of(List.of(" ", " ", " ")),
                "O",
                "O"
        );

        AiPlayerResponse response = new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",0, 0);

        ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

        when(restTemplate.postForObject(
                anyString(),
                entityCaptor.capture(),
                eq(AiPlayerResponse.class)
        )).thenReturn(response);

        // When
        aiPlayerServiceClient.getAiMove(request);

        // Then
        HttpEntity<?> capturedEntity = entityCaptor.getValue();
        assertThat(Objects.requireNonNull(capturedEntity.getHeaders().getContentType()).toString())
                .contains("application/json");
    }

    @Test
    void getAiMove_shouldThrowRuntimeException_whenRestTemplateThrowsException() {
        // Given
        AiPlayerRequest request = new AiPlayerRequest(
                "game-123",
                "TICTACTOE",
                List.of(List.of(" ", " ", " ")),
                "O",
                "O"
        );

        when(restTemplate.postForObject(
                anyString(),
                any(HttpEntity.class),
                eq(AiPlayerResponse.class)
        )).thenThrow(new RestClientException("Connection refused"));

        // When & Then
        assertThatThrownBy(() -> aiPlayerServiceClient.getAiMove(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to get AI move")
                .hasCauseInstanceOf(RestClientException.class);
    }

    @Test
    void getAiMove_shouldCallCorrectEndpoint() {
        // Given
        AiPlayerRequest request = new AiPlayerRequest(
                "game-123",
                "TICTACTOE",
                List.of(List.of(" ", " ", " ")),
                "O",
                "O"
        );

        AiPlayerResponse response = new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",0, 0);

        when(restTemplate.postForObject(
                anyString(),
                any(HttpEntity.class),
                eq(AiPlayerResponse.class)
        )).thenReturn(response);

        // When
        aiPlayerServiceClient.getAiMove(request);

        // Then
        verify(restTemplate).postForObject(
                eq(AI_SERVICE_URL + "/ai-player/move"),
                any(HttpEntity.class),
                eq(AiPlayerResponse.class)
        );
    }
}