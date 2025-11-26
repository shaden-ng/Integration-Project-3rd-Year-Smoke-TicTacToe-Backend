package be.kdg.tictactoeservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;

@Getter
public class Square {
    private final int row;
    private final int column;
    private final Symbol symbol;

    public Square(int row, int column) {
        this.row = row;
        this.column = column;
        this.symbol = Symbol.EMPTY;
    }

    @JsonIgnore
    public boolean isEmpty() {
        return this.symbol == Symbol.EMPTY;
    }

}
