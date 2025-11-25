package be.kdg.tictactoeservice.api.dto;

import be.kdg.tictactoeservice.domain.GameBoard;
import be.kdg.tictactoeservice.domain.Square;
import be.kdg.tictactoeservice.domain.Symbol;

import java.util.List;

public record BoardDto(
        List<List<Symbol>> squares
) {
    public static BoardDto from(GameBoard board) {
        Square[][] squares = board.getSquares();
        
        return new BoardDto(
            List.of(
                List.of(squares[0][0].getSymbol(), squares[0][1].getSymbol(), squares[0][2].getSymbol()),
                List.of(squares[1][0].getSymbol(), squares[1][1].getSymbol(), squares[1][2].getSymbol()),
                List.of(squares[2][0].getSymbol(), squares[2][1].getSymbol(), squares[2][2].getSymbol())
            )
        );
    }
}