package be.kdg.tictactoeservice.domain;

import be.kdg.tictactoeservice.domain.exceptions.SquareAlreadyUsedException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;

@Getter
public class Square {
    private final int row;
    private final int column;
    private Symbol symbol;

    public Square(int row, int column) {
        this.row = row;
        this.column = column;
        this.symbol = Symbol.EMPTY;
    }

    public void setSymbol(Symbol symbol) {
        if (!isEmpty()) {
            throw new SquareAlreadyUsedException();
        }
        if (symbol == Symbol.EMPTY) {
            throw new IllegalArgumentException("Cannot set symbol to EMPTY (only X or O)");
        }
        this.symbol = symbol;
    }

    @JsonIgnore
    public boolean isEmpty() {
        return this.symbol == Symbol.EMPTY;
    }

}
