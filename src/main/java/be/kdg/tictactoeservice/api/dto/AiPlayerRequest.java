package be.kdg.tictactoeservice.api.dto;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameBoard;
import be.kdg.tictactoeservice.domain.Symbol;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public record AiPlayerRequest(
        @JsonProperty("game_id") String gameId,
        @JsonProperty("game_name") String gameName,
        List<List<String>> board,
        @JsonProperty("current_player") String currentPlayer,
        @JsonProperty("ai_player") String aiPlayer
) {
    public static AiPlayerRequest fromGame(Game game, Symbol aiSymbol) {
        List<List<String>> board = convertBoardToList(game.getGameBoard());
        
        return new AiPlayerRequest(
                game.getId().toString(),
                "TICTACTOE",
                board,
                game.getCurrentTurn().toString(),
                aiSymbol.toString()
        );
    }
    
    private static List<List<String>> convertBoardToList(GameBoard gameBoard) {
        List<List<String>> board = new ArrayList<>();
        
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            List<String> rowList = new ArrayList<>();
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                Symbol symbol = gameBoard.getSquare(row, col).getSymbol();

                String value = switch (symbol) {
                    case X -> "X";
                    case O -> "O";
                    case EMPTY -> " ";
                };
                rowList.add(value);
            }
            board.add(rowList);
        }
        
        return board;
    }
}