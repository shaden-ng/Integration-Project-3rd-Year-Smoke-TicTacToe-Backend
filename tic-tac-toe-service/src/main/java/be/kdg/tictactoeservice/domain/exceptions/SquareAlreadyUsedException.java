package be.kdg.tictactoeservice.domain.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SquareAlreadyUsedException extends RuntimeException {
    public SquareAlreadyUsedException() {
        super("Square already has been used");
    }
}