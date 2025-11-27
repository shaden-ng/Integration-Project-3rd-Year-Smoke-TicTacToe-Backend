package be.kdg.tictactoeservice.domain;

import lombok.Getter;


@Getter
public class GameBoard {
    public static final int BOARD_SIZE = 3;
    private final Square[][] squares;

    public GameBoard() {
        this.squares = new Square[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                squares[row][col] = new Square(row, col);
            }
        }
    }

    public void placeSymbol(int row, int col, Symbol symbol){
        validateBoardPosition(row, col);
        squares[row][col].setSymbol(symbol);
    }

    public boolean checkWin(Symbol symbol) {
        return checkHorizontalWins(symbol) ||
                checkVerticalWins(symbol) ||
                checkDiagonalWinTL(symbol) ||
                checkDiagonalWinTR(symbol);
    }



    public Square getSquare(int row, int col) {
        validateBoardPosition(row, col);
        return squares[row][col];
    }

    private void validateBoardPosition(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            throw new IllegalArgumentException("Invalid board position: (" + row + ", " + col + ")");
        }
    }

    private boolean checkHorizontalWins(Symbol symbol) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            if (squares[row][0].getSymbol() == symbol &&
                    squares[row][1].getSymbol() == symbol &&
                    squares[row][2].getSymbol() == symbol) {
                return true;
            }
        }
        return false;
    }

    private boolean checkVerticalWins(Symbol symbol) {
        for (int col = 0; col < BOARD_SIZE; col++) {
            if (squares[0][col].getSymbol() == symbol &&
                    squares[1][col].getSymbol() == symbol &&
                    squares[2][col].getSymbol() == symbol) {
                return true;
            }
        }
        return false;
    }

    private boolean checkDiagonalWinTL(Symbol symbol) {

        return squares[0][0].getSymbol() == symbol &&
                squares[1][1].getSymbol() == symbol &&
                squares[2][2].getSymbol() == symbol;
    }

    private boolean checkDiagonalWinTR(Symbol symbol) {

        return squares[0][2].getSymbol() == symbol &&
                squares[1][1].getSymbol() == symbol &&
                squares[2][0].getSymbol() == symbol;
    }

    public boolean isFull() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (squares[row][col].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public String encodeBoardState() {
        StringBuilder sb = new StringBuilder(BOARD_SIZE * BOARD_SIZE);
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Symbol symbol = squares[row][col].getSymbol();
                sb.append(symbol == Symbol.X ? 'X' :
                        symbol == Symbol.O ? 'O' : '-');
            }
        }
        return sb.toString();
    }

    public void decodeBoardState(String boardState) {
        if (boardState == null || boardState.length() != BOARD_SIZE * BOARD_SIZE) {
            throw new IllegalArgumentException("Invalid board state");
        }

        int index = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Symbol symbol = switch (boardState.charAt(index++)) {
                    case 'X' -> Symbol.X;
                    case 'O' -> Symbol.O;
                    case '-' -> Symbol.EMPTY;
                    default -> throw new IllegalArgumentException("Invalid symbol at position " + (index - 1));
                };
                if (symbol != Symbol.EMPTY) {
                    squares[row][col].setSymbol(symbol);
                }
            }
        }
    }

}
