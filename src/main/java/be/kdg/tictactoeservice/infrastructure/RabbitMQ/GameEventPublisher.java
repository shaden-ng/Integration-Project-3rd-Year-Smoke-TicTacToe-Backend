package be.kdg.tictactoeservice.infrastructure.RabbitMQ;

import be.kdg.tictactoeservice.api.dto.GameAchievementDto;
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
                "http://localhost:5174",
                2,
                2,
                "https://cdn.pixabay.com/photo/2023/01/22/23/16/tic-tac-toe-7737546_640.jpg",
                "https://m.media-amazon.com/images/I/81t1JR00lDL.png",
                new String[]{"https://play-lh.googleusercontent.com/pIA_lXlHoV1DmyPNDtF3Ncz7ARDk7vf9WYPrLwufJkppkWs-eixQ1T14qIXsrH-M8Po"},
                new String[]{
                        "Java 17+",
                        "Internet connection"
                },
                new String[]{
                        "Online multiplayer",
                        "Ranked matches",
                        "Achievements system"
                },
                "TtT Inc.",
                LocalDateTime.of(2024, 10, 1, 0, 0),
                false,
                List.of(
                        new GameAchievementDto(
                                "Three of a kind!",
                                "Win three consecutively Tic-Tac-Toe games",
                                "https://png.pngtree.com/thumb_back/fh260/background/20240810/pngtree-three-of-kind-with-three-of-aces-king-and-queen-in-image_16127527.jpg",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 3}",
                                true
                        ),
                        new GameAchievementDto(
                                "First Victory",
                                "Win your first Tic-Tac-Toe game",
                                "https://example.com/icons/first-win.png",
                                100,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 1}",
                                true
                        ),
                        new GameAchievementDto(
                                "Tic-Tac-Toe Master",
                                "Win 10 Tic-Tac-Toe games",
                                "https://example.com/icons/master.png",
                                500,
                                "WIN_COUNT",
                                "{\"targetWinCount\": 10}",
                                true
                        ),
                        new GameAchievementDto(
                                "Perfect Game",
                                "Win without your opponent scoring",
                                "https://example.com/icons/perfect.png",
                                250,
                                "CUSTOM_PATTERN",
                                "{\"pattern\": \"perfect_game\"}",
                                false
                        )
                )
        );

        logger.info("Publishing GameRegistered event for Tic-Tac-Toe (id={})", tttGameId);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                RabbitMQTopology.GAME_REGISTERED_ROUTING_KEY,
                event
        );
    }
}