package be.kdg.tictactoeservice.infrastructure.RabbitMQ;

import be.kdg.tictactoeservice.application.GameService;
import be.kdg.tictactoeservice.domain.PlayerType;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.CancelGameRequestEvent;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.StartGameRequestEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameEventListener {
    private static final Logger logger = LoggerFactory.getLogger(GameEventListener.class);

    private final GameService gameService;
    private final String gameId;

    public GameEventListener(GameService gameService,@Value("${game.id}") String gameId) {
        this.gameService = gameService;
        this.gameId = gameId;
    }

    @RabbitListener(queues = RabbitMQTopology.START_GAME_REQUEST_QUEUE)
    public void handleStartGameRequest(StartGameRequestEvent event) {
        logger.info("Received StartGameRequest for lobby {} with {} players",
                event.lobbyId(), event.playerIds().size());

        List<PlayerType> types = event.playerTypes()
                .stream()
                .map(PlayerType::valueOf)
                .toList();

        if(!event.catalogGameId().toString().equals(gameId)){
            return;
        }

        try {

            gameService.createGame(
                    event.lobbyId(),
                    event.playerIds(),
                    event.playerNames(),
                    types
            );
        } catch (Exception e) {
            logger.error("Failed to create game for lobby {}: {}",
                    event.lobbyId(), e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQTopology.GAME_CANCELED_QUEUE)
    public void handleGameCanceled(CancelGameRequestEvent event) {
        logger.info("Received CancelGameRequestEvent for game {} with reason: {}",
                event.gameInstanceId(), event.reason());

        try {

            gameService.cancelGame(event.gameInstanceId());

        } catch (Exception e) {
            logger.error("Failed to cancel game for game {}: {}",
                    event.gameInstanceId(), e.getMessage(), e);
        }
    }

}