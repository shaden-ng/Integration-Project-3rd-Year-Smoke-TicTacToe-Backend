package be.kdg.tictactoeservice.api.dto;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameBoard;
import be.kdg.tictactoeservice.domain.GameStatus;
import be.kdg.tictactoeservice.domain.Player;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameDto(
        UUID id,
        Player player1,
        Player player2,
        String currentTurn,
        GameStatus status,
        GameBoard board, //still need to fix this
        LocalDateTime startTime
) {
    public static GameDto from(Game game) {
        return new GameDto(
            game.getId(),
            game.getPlayer1(),
            game.getPlayer2() != null ? game.getPlayer2() : null,
            game.getCurrentTurn(),
            game.getGameStatus(),
            game.getGameBoard(),
            game.getStartTime()
        );
    }
}