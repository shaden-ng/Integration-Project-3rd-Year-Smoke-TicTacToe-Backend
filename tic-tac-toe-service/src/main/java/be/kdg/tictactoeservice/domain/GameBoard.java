package be.kdg.tictactoeservice.domain;

import java.util.ArrayList;
import java.util.List;

public class GameBoard {
    public static final int BOARD_SIZE = 3;

    private List<Square> squares;

    public void placeSymbol(){

    }

    public void checkWin(){

    }

    public GameBoard() {
        this.squares = new ArrayList<>();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                squares.add(new Square(row, col));
            }
        }
    }

    public List<Square> getSquares() {
        return squares;
    }

}
