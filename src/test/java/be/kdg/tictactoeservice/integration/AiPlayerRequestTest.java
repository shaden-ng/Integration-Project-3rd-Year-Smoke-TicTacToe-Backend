package be.kdg.tictactoeservice.integration;

import be.kdg.tictactoeservice.api.dto.AiPlayerRequest;
import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.Symbol;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AiPlayerRequestTest {

    @Test
    void fromGame_shouldCreateRequestWithCorrectGameId() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.gameId()).isEqualTo(game.getId().toString());
    }

    @Test
    void fromGame_shouldSetGameNameToTICTACTOE() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.gameName()).isEqualTo("TICTACTOE");
    }

    @Test
    void fromGame_shouldConvertEmptyBoard_toSpaces() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.board()).hasSize(3);
        for (List<String> row : request.board()) {
            assertThat(row).hasSize(3);
            for (String cell : row) {
                assertThat(cell).isEqualTo(" ");
            }
        }
    }

    @Test
    void fromGame_shouldConvertBoardWithMoves_correctly() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        game.play(player1Id, 0, 0); // X at (0,0)
        game.play(player2Id, 1, 1); // O at (1,1)
        game.play(player1Id, 0, 1); // X at (0,1)

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.board().get(0).get(0)).isEqualTo("X");
        assertThat(request.board().get(0).get(1)).isEqualTo("X");
        assertThat(request.board().get(1).get(1)).isEqualTo("O");
        assertThat(request.board().get(0).get(2)).isEqualTo(" ");
        assertThat(request.board().get(2).get(2)).isEqualTo(" ");
    }

    @Test
    void fromGame_shouldSetCurrentPlayer_toGameCurrentTurn() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // Initial turn is X
        assertThat(game.getCurrentTurn()).isEqualTo(Symbol.X);

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.currentPlayer()).isEqualTo("X");
    }

    @Test
    void fromGame_shouldSetCurrentPlayer_toO_afterFirstMove() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        game.play(player1Id, 0, 0); // After X plays, turn becomes O

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.currentPlayer()).isEqualTo("O");
    }

    @Test
    void fromGame_shouldSetAiPlayer_toProvidedSymbol() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // When
        AiPlayerRequest requestWithO = AiPlayerRequest.fromGame(game, Symbol.O);
        AiPlayerRequest requestWithX = AiPlayerRequest.fromGame(game, Symbol.X);

        // Then
        assertThat(requestWithO.aiPlayer()).isEqualTo("O");
        assertThat(requestWithX.aiPlayer()).isEqualTo("X");
    }

    @Test
    void fromGame_shouldCreate3x3Board() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.O);

        // Then
        assertThat(request.board()).hasSize(3);
        request.board().forEach(row -> assertThat(row).hasSize(3));
    }

    @Test
    void fromGame_shouldConvertNearlyFullBoard_correctly() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // Create a board pattern that won't trigger any win condition
        // Final board should look like:
        // X | O | X
        // O | X | O
        // O | X | _
        game.play(player1Id, 0, 0); // X at (0,0)
        game.play(player2Id, 0, 1); // O at (0,1)
        game.play(player1Id, 0, 2); // X at (0,2)
        game.play(player2Id, 1, 0); // O at (1,0)
        game.play(player1Id, 1, 1); // X at (1,1)
        game.play(player2Id, 1, 2); // O at (1,2)
        game.play(player1Id, 2, 1); // X at (2,1)
        game.play(player2Id, 2, 0); // O at (2,0)
        // Leave (2,2) empty

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.X);

        // Then - Verify the board conversion
        assertThat(request.board().get(0)).containsExactly("X", "O", "X");
        assertThat(request.board().get(1)).containsExactly("O", "X", "O");
        assertThat(request.board().get(2)).containsExactly("O", "X", " ");
    }

    @Test
    void fromGame_shouldHandlePartialBoard_withCorrectPositions() {
        // Given
        UUID player1Id = UUID.randomUUID();
        UUID player2Id = UUID.randomUUID();
        Game game = new Game(player1Id, player2Id);

        // Create a specific board state
        game.play(player1Id, 2, 2); // X in bottom-right
        game.play(player2Id, 0, 0); // O in top-left

        // When
        AiPlayerRequest request = AiPlayerRequest.fromGame(game, Symbol.X);

        // Then
        assertThat(request.board().get(0).getFirst()).isEqualTo("O");
        assertThat(request.board().get(2).get(2)).isEqualTo("X");
        assertThat(request.board().get(1).get(1)).isEqualTo(" ");
    }
}