package be.kdg.tictactoeservice.messaging.events;

import be.kdg.tictactoeservice.domain.GameStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameStarted(
        UUID gameId,
        UUID player1Id,
        UUID player2Id,
        GameStatus status,
        LocalDateTime startTime,
        String gameName
) {

}