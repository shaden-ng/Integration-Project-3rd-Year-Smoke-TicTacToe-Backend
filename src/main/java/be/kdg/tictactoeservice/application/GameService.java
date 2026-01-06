package be.kdg.tictactoeservice.application;

import be.kdg.tictactoeservice.api.dto.AiPlayerRequest;
import be.kdg.tictactoeservice.api.dto.AiPlayerResponse;
import be.kdg.tictactoeservice.domain.*;
import be.kdg.tictactoeservice.domain.exceptions.GameNotFoundException;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.GameEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    private final GameRepository gameRepository;
    private final GameEventPublisher eventPublisher;
    private final AiPlayerServiceClient aiPlayerServiceClient;

    public GameService(
            GameRepository gameRepository,
            GameEventPublisher eventPublisher,
            AiPlayerServiceClient aiPlayerServiceClient) {
        this.gameRepository = gameRepository;
        this.eventPublisher = eventPublisher;
        this.aiPlayerServiceClient = aiPlayerServiceClient;
    }

    public Game createGameWithoutLobby(UUID player1Id, UUID player2Id) {

        Game game = new Game(player1Id, player2Id);

        logger.info("A tic-tac-toe game has started with id={}", game.getId());

        gameRepository.save(game);

        return game;
    }

    public void createGame(UUID lobbyId, List<UUID> playerIds, List<String> playerNames, List<PlayerType> playerTypes) {

        if (lobbyId == null) {
            throw new IllegalArgumentException("Lobby ID cannot be null");
        }

        if (playerIds.size() != 2) {
            throw new IllegalArgumentException("Tic-Tac-Toe requires exactly 2 players");
        }

        if (playerNames == null || playerNames.size() != 2) {
            throw new IllegalArgumentException("Player names are required for both players");
        }

        Game game = new Game(
                playerIds.get(0),
                playerIds.get(1),
                lobbyId,
                playerNames.get(0),
                playerNames.get(1),
                playerTypes.get(0),
                playerTypes.get(1)
        );

        gameRepository.save(game);

        eventPublisher.publishGameStarted(game, lobbyId);

        logger.info("Created game {} for lobby {}", game.getId(), lobbyId);

    }


    public Game makeMove(UUID gameId, UUID playerId, int row, int col) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        game.play(playerId, row, col);

        gameRepository.save(game);

        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            eventPublisher.publishGameFinished(game);
            logger.info("Game {} finished with result: {}", gameId, game.getGameStatus().name());
        }

        return game;
    }

    public Game findById(UUID gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

    public List<Game> findAll() {
        return gameRepository.findAll();
    }

    public Game cancelGame(UUID gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        if (game.getGameStatus() == GameStatus.IN_PROGRESS) {
            game.changeGameStatus(GameStatus.CANCELLED);
            gameRepository.save(game);
        }
        return game;
    }
    public Game makeAiMove(UUID gameId) {

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        Symbol aiSymbol = Symbol.O;
        UUID aiPlayerId = game.getPlayer2Id();

        logger.info("AI move for the game {} is being requested and it has this symbol: {}", gameId, aiSymbol);

        AiPlayerRequest aiRequest = AiPlayerRequest.fromGame(game, aiSymbol);
        AiPlayerResponse aiResponse = aiPlayerServiceClient.getAiMove(aiRequest);

        logger.info("AI made this move: ({}, {})", aiResponse.row(), aiResponse.col());

        game.play(aiPlayerId, aiResponse.row(), aiResponse.col());
        gameRepository.save(game);

        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            eventPublisher.publishGameFinished(game);
            logger.info("Game vs AI {} finished with result: {}", gameId, game.getGameStatus().name());
        }

        return game;
    }
}
