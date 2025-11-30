package be.kdg.tictactoeservice.infrastructure.RabbitMQ.events;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;


public record GameStartedEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        UUID gameInstanceId,
        UUID lobbyId,
        List<UUID> playerIds
)   implements GameEvent {
    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_STARTED;
    }
}