package be.kdg.tictactoeservice.domain.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PlayerNotInGameException extends RuntimeException {
    public PlayerNotInGameException() {
        super("Player not in game");
    }
}