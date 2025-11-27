package be.kdg.tictactoeservice.domain.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class GameAlreadyFinishedException extends RuntimeException {
    public GameAlreadyFinishedException() {
        super("Game is already finished");
    }
}