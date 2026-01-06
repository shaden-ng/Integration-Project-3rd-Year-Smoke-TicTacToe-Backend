package be.kdg.tictactoeservice.api.dto;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameStatus;
import be.kdg.tictactoeservice.domain.PlayerType;
import be.kdg.tictactoeservice.domain.Symbol;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameDto(
        UUID id,
        UUID player1,
        UUID player2,
        String player1Name,
        String player2Name,
        PlayerType player1Type,
        PlayerType player2Type,
        Symbol currentTurn,
        GameStatus status,
        BoardDto board,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
    public static GameDto from(Game game) {
        return new GameDto(
                game.getId(),
                game.getPlayer1Id(),
                game.getPlayer2Id() != null ? game.getPlayer2Id() : null,
                game.getPlayer1Name(),
                game.getPlayer2Name(),
                game.getPlayer1Type(),
                game.getPlayer2Type(),
                game.getCurrentTurn(),
                game.getGameStatus(),
                BoardDto.from(game.getGameBoard()),
                game.getStartTime(),
                game.getEndTime()
        );
    }
}