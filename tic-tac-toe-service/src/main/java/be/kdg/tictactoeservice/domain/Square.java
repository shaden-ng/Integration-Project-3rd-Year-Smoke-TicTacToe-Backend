package be.kdg.tictactoeservice.domain;

import lombok.Getter;

@Getter
public class Square {
    private int row;
    private int column;
    private Symbol symbol;

    public Square(int row, int column) {
        this.row = row;
        this.column = column;
        this.symbol = Symbol.EMPTY;
    }

    public boolean isEmpty() {
        return this.symbol == Symbol.EMPTY;
    }

}
