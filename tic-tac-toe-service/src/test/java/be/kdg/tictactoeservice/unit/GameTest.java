package be.kdg.tictactoeservice.unit;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class GameTest {

    @Test
    @DisplayName("Complete game - Player 1 wins with diagonal")
    void completeGame_player1WinsDiagonal() {

        // Given
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        Game game = new Game(player1, player2);

        // When
        game.play(player1, 0, 0);
        game.play(player2, 0, 1);
        game.play(player1, 1, 1);
        game.play(player2, 0, 2);
        game.play(player1, 2, 2);

        // Then
        assertThat(game.getGameStatus()).isEqualTo(GameStatus.FIRST_PLAYER_WIN);
        assertThat(game.getEndTime()).isNotNull();
    }

    @Test
    @DisplayName("Complete game - Draw")
    void completeGame_draw() {
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        Game game = new Game(player1, player2);

        game.play(player1, 0, 0);  // X
        game.play(player2, 0, 1);  // O
        game.play(player1, 0, 2);  // X
        game.play(player2, 1, 0);  // O
        game.play(player1, 1, 1);  // X
        game.play(player2, 2, 2);  // O
        game.play(player1, 1, 2);  // X
        game.play(player2, 2, 0);  // O
        game.play(player1, 2, 1);  // X

        assertThat(game.getGameStatus()).isEqualTo(GameStatus.DRAW);
        assertThat(game.getGameBoard().isFull()).isTrue();
    }

}
