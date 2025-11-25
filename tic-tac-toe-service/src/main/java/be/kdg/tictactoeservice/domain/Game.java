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
    private Symbol currentTurn;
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
        this.currentTurn = Symbol.X;
        this.startTime = LocalDateTime.now();
    }

    public void play(UUID playerId, int row, int col){

        Symbol playerSymbol = getPlayerSymbol(playerId);
        gameBoard.placeSymbol(row, col, playerSymbol);

        updateGameStatus(playerSymbol);

        //will change turn
        if (gameStatus == GameStatus.IN_PROGRESS) {

            if (currentTurn == Symbol.X) {
                currentTurn = Symbol.O;
            } else {
                currentTurn = Symbol.X;
            }
        }

    }

    private void updateGameStatus(Symbol lastPlayed) {
        if (gameBoard.checkWin(lastPlayed)) {
            if (lastPlayed == Symbol.X) {
                changeGameStatus(GameStatus.FIRST_PLAYER_WIN);
            } else {
                changeGameStatus(GameStatus.SECOND_PLAYER_WIN);
            }
        } else if (gameBoard.isFull()) {
            changeGameStatus(GameStatus.DRAW);
        }
    }

    public void changeGameStatus(GameStatus newGameStatus) {
        this.gameStatus = newGameStatus;
        if (newGameStatus != GameStatus.IN_PROGRESS && this.endTime == null) {
            this.endTime = LocalDateTime.now();
        }
    }

    private Symbol getPlayerSymbol(UUID playerId) {
        if (player1Id.equals(playerId)) {
            return Symbol.X;
        } else if (player2Id.equals(playerId)) {
            return Symbol.O;
        }
        throw new IllegalArgumentException("Player not in game");
    }

}
