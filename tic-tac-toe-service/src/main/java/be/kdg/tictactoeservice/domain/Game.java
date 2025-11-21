package be.kdg.tictactoeservice.domain;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Game {

    private UUID id;
    private GameBoard gameBoard;
    private GameStatus gameStatus;
    private int maxMove; // take gameboard.size * 2
    private UUID player1Id;
    private UUID player2Id;
    private String currentTurn;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public Game(UUID player1Id, UUID player2Id) {
        if (player1Id == null) {
            throw new IllegalArgumentException("player1Id is required");
        }
        if (player1Id.equals(player2Id)) {
            throw new IllegalArgumentException("Players must be different");
        }

        this.id = UUID.randomUUID();
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.gameBoard = new GameBoard();
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.currentTurn = player1Id.toString();
        this.startTime = LocalDateTime.now();
    }

    public void play(){
    }

    public void changeGameStatus(GameStatus newGameStatus) {
        this.gameStatus = newGameStatus;
        if (newGameStatus != GameStatus.IN_PROGRESS && this.endTime == null) {
            this.endTime = LocalDateTime.now();
        }
    }
}
