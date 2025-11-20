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
    private Player player1;
    private Player player2;
    private String currentTurn;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public Game(String player1Id, String player2Id) {
        if (player1Id == null || player1Id.isBlank()) {
            throw new IllegalArgumentException("player1Id is required");
        }
        if (player1Id.equals(player2Id)) {
            throw new IllegalArgumentException("Players must be different");
        }

        this.id = UUID.randomUUID();
        this.player1 = new Account(player1Id, Symbol.X);
        this.player2 = player2Id != null ? new Account(player2Id, Symbol.O) : null;
        this.gameBoard = new GameBoard();
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.currentTurn = player1Id;
        this.startTime = LocalDateTime.now();
    }

    public void play(){
    }

    public void changeGameStatus(GameStatus newGameStatus){

    }
}
