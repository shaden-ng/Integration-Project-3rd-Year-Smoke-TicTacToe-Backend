//package be.kdg.tictactoeservice.integration;
//
//import be.kdg.tictactoeservice.domain.Game;
//import be.kdg.tictactoeservice.domain.GameRepository;
//import be.kdg.tictactoeservice.domain.GameStatus;
//import be.kdg.tictactoeservice.domain.Symbol;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//class GameRepositoryIntegrationTest extends AbstractIntegrationTest {
//
//    @Autowired
//    private GameRepository gameRepository;
//
//    @Test
//    @DisplayName("Save game persists to database")
//    void save_game_persistsToDatabase() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//        Game game = new Game(player1Id, player2Id);
//        game.play(player1Id, 0, 0);
//
//        // When
//        gameRepository.save(game);
//
//        // Then
//        Optional<Game> found = gameRepository.findById(game.getId());
//        assertThat(found).isPresent();
//        assertThat(found.get().getPlayer1Id()).isEqualTo(player1Id);
//        assertThat(found.get().getPlayer2Id()).isEqualTo(player2Id);
//        assertThat(found.get().getGameBoard().getSquare(0, 0).getSymbol())
//            .isEqualTo(Symbol.X);
//    }
//
//    @Test
//    @DisplayName("Find by ID returns empty for non-existent game")
//    void findById_nonExistentGame_returnsEmpty() {
//        // Given
//        UUID nonExistentId = UUID.randomUUID();
//
//        // When
//        Optional<Game> found = gameRepository.findById(nonExistentId);
//
//        // Then
//        assertThat(found).isEmpty();
//    }
//
//    @Test
//    @DisplayName("Save and retrieve game with completed status")
//    void saveAndRetrieve_completedGame_maintainsState() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//        Game game = new Game(player1Id, player2Id);
//
//        // Make winning moves
//        game.play(player1Id, 0, 0);
//        game.play(player2Id, 1, 0);
//        game.play(player1Id, 0, 1);
//        game.play(player2Id, 1, 1);
//        game.play(player1Id, 0, 2);
//
//        // When
//        gameRepository.save(game);
//        Optional<Game> retrieved = gameRepository.findById(game.getId());
//
//        // Then
//        assertThat(retrieved).isPresent();
//        assertThat(retrieved.get().getGameStatus())
//            .isEqualTo(GameStatus.FIRST_PLAYER_WIN);
//        assertThat(retrieved.get().getEndTime()).isNotNull();
//    }
//
//    @Test
//    @DisplayName("Board state encoding and decoding works correctly")
//    void boardStateEncodingDecoding_worksCorrectly() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//        Game game = new Game(player1Id, player2Id);
//
//        game.play(player1Id, 0, 0); // X
//        game.play(player2Id, 1, 1); // O
//        game.play(player1Id, 2, 2); // X
//
//        // When
//        gameRepository.save(game);
//        Optional<Game> retrieved = gameRepository.findById(game.getId());
//
//        // Then
//        assertThat(retrieved).isPresent();
//        Game retrievedGame = retrieved.get();
//        assertThat(retrievedGame.getGameBoard().getSquare(0, 0).getSymbol())
//            .isEqualTo(Symbol.X);
//        assertThat(retrievedGame.getGameBoard().getSquare(1, 1).getSymbol())
//            .isEqualTo(Symbol.O);
//        assertThat(retrievedGame.getGameBoard().getSquare(2, 2).getSymbol())
//            .isEqualTo(Symbol.X);
//        assertThat(retrievedGame.getGameBoard().getSquare(0, 1).getSymbol())
//            .isEqualTo(Symbol.EMPTY);
//    }
//}