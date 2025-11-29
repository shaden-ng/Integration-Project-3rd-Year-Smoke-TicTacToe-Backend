package be.kdg.tictactoeservice.integration;

import be.kdg.tictactoeservice.api.dto.AiPlayerRequest;
import be.kdg.tictactoeservice.api.dto.AiPlayerResponse;
import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import be.kdg.tictactoeservice.domain.Symbol;
import be.kdg.tictactoeservice.domain.exceptions.GameNotFoundException;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.GameEventPublisher;
import be.kdg.tictactoeservice.application.AiPlayerServiceClient;
import be.kdg.tictactoeservice.application.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceAiMoveTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GameEventPublisher eventPublisher;

    @Mock
    private AiPlayerServiceClient aiPlayerServiceClient;

    private GameService gameService;

    private UUID player1Id;
    private UUID player2Id;
    private UUID gameId;

    @BeforeEach
    void setUp() {
        gameService = new GameService(gameRepository, eventPublisher, aiPlayerServiceClient);
        player1Id = UUID.randomUUID();
        player2Id = UUID.randomUUID();
        gameId = UUID.randomUUID();
    }

    @Test
    void makeAiMove_shouldCallAiServiceWithCorrectRequest_whenGameExists() {
        // Given
        Game game = new Game(player1Id, player2Id);
        // Make first move so AI can move
        game.play(player1Id, 0, 0);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        ArgumentCaptor<AiPlayerRequest> requestCaptor = ArgumentCaptor.forClass(AiPlayerRequest.class);

        // When
        gameService.makeAiMove(gameId);

        // Then
        verify(aiPlayerServiceClient).getAiMove(requestCaptor.capture());

        AiPlayerRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.gameId()).isEqualTo(game.getId().toString());
        assertThat(capturedRequest.gameName()).isEqualTo("TICTACTOE");
        assertThat(capturedRequest.currentPlayer()).isEqualTo("O");
        assertThat(capturedRequest.aiPlayer()).isEqualTo("O");
        assertThat(capturedRequest.board()).hasSize(3);
    }

    @Test
    void makeAiMove_shouldPlaceAiMoveOnBoard_whenAiReturnsValidMove() {
        // Given
        Game game = new Game(player1Id, player2Id);
        game.play(player1Id, 0, 0); // X plays first

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        // When
        Game updatedGame = gameService.makeAiMove(gameId);

        // Then
        assertThat(updatedGame.getGameBoard().getSquare(1, 1).getSymbol()).isEqualTo(Symbol.O);
        assertThat(updatedGame.getGameBoard().getSquare(0, 0).getSymbol()).isEqualTo(Symbol.X);
    }

    @Test
    void makeAiMove_shouldSaveGame_afterAiMakesMove() {
        // Given
        Game game = new Game(player1Id, player2Id);
        game.play(player1Id, 0, 0);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        // When
        gameService.makeAiMove(gameId);

        // Then
        verify(gameRepository).save(game);
    }

    @Test
    void makeAiMove_shouldThrowGameNotFoundException_whenGameDoesNotExist() {
        // Given
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> gameService.makeAiMove(gameId))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining(gameId.toString());

        verify(aiPlayerServiceClient, never()).getAiMove(any());
        verify(gameRepository, never()).save(any());
    }

    @Test
    void makeAiMove_shouldUpdateCurrentTurn_afterAiPlays() {
        // Given
        Game game = new Game(player1Id, player2Id);
        game.play(player1Id, 0, 0); // X plays, turn becomes O
        
        assertThat(game.getCurrentTurn()).isEqualTo(Symbol.O);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        // When
        Game updatedGame = gameService.makeAiMove(gameId);

        // Then
        assertThat(updatedGame.getCurrentTurn()).isEqualTo(Symbol.X);
    }

    @Test
    void makeAiMove_shouldHandleMultipleMoves_inSequence() {
        // Given
        Game game = new Game(player1Id, player2Id);
        
        // Player 1 (X) plays at (0,0)
        game.play(player1Id, 0, 0);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        // When - AI (O) makes first move
        Game afterFirstAiMove = gameService.makeAiMove(gameId);

        // Then
        assertThat(afterFirstAiMove.getGameBoard().getSquare(0, 0).getSymbol()).isEqualTo(Symbol.X);
        assertThat(afterFirstAiMove.getGameBoard().getSquare(1, 1).getSymbol()).isEqualTo(Symbol.O);
        assertThat(afterFirstAiMove.getCurrentTurn()).isEqualTo(Symbol.X);
        
        verify(gameRepository, times(1)).save(game);
    }

    @Test
    void makeAiMove_shouldConvertBoardCorrectly_withMixedSymbols() {
        // Given
        Game game = new Game(player1Id, player2Id);
        game.play(player1Id, 0, 0); // X
        game.play(player2Id, 1, 1); // O
        game.play(player1Id, 0, 1); // X
        
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",2, 2));

        ArgumentCaptor<AiPlayerRequest> requestCaptor = ArgumentCaptor.forClass(AiPlayerRequest.class);

        // When
        gameService.makeAiMove(gameId);

        // Then
        verify(aiPlayerServiceClient).getAiMove(requestCaptor.capture());
        
        AiPlayerRequest request = requestCaptor.getValue();
        assertThat(request.board().get(0).get(0)).isEqualTo("X");
        assertThat(request.board().get(0).get(1)).isEqualTo("X");
        assertThat(request.board().get(1).get(1)).isEqualTo("O");
        assertThat(request.board().get(0).get(2)).isEqualTo(" ");
        assertThat(request.board().get(2).get(0)).isEqualTo(" ");
    }

    @Test
    void makeAiMove_shouldUseSymbolO_forAiPlayer() {
        // Given
        Game game = new Game(player1Id, player2Id);
        game.play(player1Id, 0, 0);

        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(aiPlayerServiceClient.getAiMove(any(AiPlayerRequest.class)))
                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));

        ArgumentCaptor<AiPlayerRequest> requestCaptor = ArgumentCaptor.forClass(AiPlayerRequest.class);

        // When
        gameService.makeAiMove(gameId);

        // Then
        verify(aiPlayerServiceClient).getAiMove(requestCaptor.capture());
        assertThat(requestCaptor.getValue().aiPlayer()).isEqualTo("O");
    }
}