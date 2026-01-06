package be.kdg.tictactoeservice.domain;

import be.kdg.tictactoeservice.domain.exceptions.PlayerNotInGameException;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
public class Game {

    private UUID id;
    private UUID lobbyId;
    private GameBoard gameBoard;
    private GameStatus gameStatus;
    private int maxMove; // take gameboard.size * 2
    private UUID player1Id;
    private UUID player2Id;// should be a player object
    private String player1Name;
    private String player2Name;
    private PlayerType player1Type;
    private PlayerType player2Type;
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
        this.lobbyId = null;
        this.gameBoard = new GameBoard();
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.currentTurn = Symbol.X;
        this.startTime = LocalDateTime.now();
    }

    public Game(UUID player1Id, UUID player2Id, UUID lobbyId, String player1Name, String player2Name, PlayerType player1Type,  PlayerType player2Type) {
        this.id = UUID.randomUUID();
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.lobbyId = lobbyId;
        this.gameBoard = new GameBoard();
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.currentTurn = Symbol.X;
        this.startTime = LocalDateTime.now();
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.player1Type = player1Type;
        this.player2Type = player2Type;
        this.endTime = null;
    }

    public Game(UUID id, UUID player1Id, UUID player2Id, UUID lobbyId, String player1Name, String player2Name,
         GameStatus gameStatus, Symbol currentTurn, LocalDateTime startTime, LocalDateTime endTime, String boardState, PlayerType player1Type, PlayerType player2Type) {
        this.id = id;
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.lobbyId = lobbyId;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.gameStatus = gameStatus;
        this.currentTurn = currentTurn;
        this.startTime = startTime;
        this.endTime = endTime;
        this.gameBoard = new GameBoard();
        this.gameBoard.decodeBoardState(boardState);
        this.player1Type = player1Type;
        this.player2Type = player2Type;
    }

    public boolean canPlay() {
        return player2Id != null && gameStatus == GameStatus.IN_PROGRESS;
    }

    public void play(UUID playerId, int row, int col){

        if (!canPlay()) {
            throw new IllegalStateException("Cannot play: " +
                    (player2Id == null ? "waiting for second player" : "game is finished"));
        }

        Symbol playerSymbol = getPlayerSymbol(playerId);

        if (playerSymbol != currentTurn) {
            throw new IllegalStateException("It's not your turn");
        }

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
        throw new PlayerNotInGameException();
    }

    public UUID getWinnerId() {
        return switch (gameStatus) {
            case FIRST_PLAYER_WIN -> player1Id;
            case SECOND_PLAYER_WIN -> player2Id;
            default -> null;  // Draw or in progress
        };
    }

}
