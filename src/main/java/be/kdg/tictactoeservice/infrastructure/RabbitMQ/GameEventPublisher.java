package be.kdg.tictactoeservice.infrastructure.RabbitMQ;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.GameFinishedEvent;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.GameRegisteredEvent;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.GameStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class GameEventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(GameEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final UUID tttGameId;

    public GameEventPublisher(RabbitTemplate rabbitTemplate, @Value("${game.id}") UUID tttGameId) {
        this.rabbitTemplate = rabbitTemplate;
        this.tttGameId = tttGameId;
    }

    public void publishGameStarted(Game game,UUID lobbyId) {
        GameStartedEvent event = new GameStartedEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                tttGameId,
                game.getId(),
                lobbyId,
                List.of(game.getPlayer1Id(), game.getPlayer2Id())
        );

        logger.info("Publishing GameStarted event for game instance {}", game.getId());

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                RabbitMQTopology.GAME_STARTED_ROUTING_KEY,
                event
        );
    }

    public void publishGameFinished(Game game) {
        GameFinishedEvent event = new GameFinishedEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                game.getLobbyId(),
                tttGameId,
                game.getId(),
                game.getWinnerId(),
                game.getGameStatus().name()
        );

        logger.info("Publishing GameFinished event for game instance {} with result {}",
                game.getId(), game.getGameStatus().name());

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                RabbitMQTopology.GAME_FINISHED_ROUTING_KEY,
                event
        );
    }

    public void publishGameRegistration() {
        GameRegisteredEvent event = new GameRegisteredEvent(
                UUID.randomUUID(),
                LocalDateTime.now(),
                tttGameId,
                "Tic-Tac-Toe",
                "Classic 3x3 Tic-Tac-Toe game",
                BigDecimal.valueOf(100),
                "http://localhost:8080",
                2,
                2
        );

        logger.info("Publishing GameRegistered event for Tic-Tac-Toe (id={})", tttGameId);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                RabbitMQTopology.GAME_REGISTERED_ROUTING_KEY,
                event
        );
    }
}