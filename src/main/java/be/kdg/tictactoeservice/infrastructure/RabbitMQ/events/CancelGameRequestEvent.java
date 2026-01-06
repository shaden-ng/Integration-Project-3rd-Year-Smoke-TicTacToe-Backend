package be.kdg.tictactoeservice.infrastructure.RabbitMQ.events;

import java.util.UUID;

public record CancelGameRequestEvent(
        UUID lobbyId,
        UUID gameInstanceId,
        String reason
) {}