package be.kdg.tictactoeservice.domain.exceptions;

public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }
}