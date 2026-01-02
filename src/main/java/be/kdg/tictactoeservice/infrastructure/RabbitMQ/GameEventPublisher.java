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
    private final String tttFrontendUrl;

    public GameEventPublisher(RabbitTemplate rabbitTemplate, @Value("${game.id}") UUID tttGameId, @Value("${game.frontend.url}") String tttFrontendUrl ) {
        this.rabbitTemplate = rabbitTemplate;
        this.tttGameId = tttGameId;
        this.tttFrontendUrl = tttFrontendUrl;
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
                tttFrontendUrl,
                2,
                2,
                "https://m.media-amazon.com/images/I/81t1JR00lDL.png",
                new String[]{"https://play-lh.googleusercontent.com/pIA_lXlHoV1DmyPNDtF3Ncz7ARDk7vf9WYPrLwufJkppkWs-eixQ1T14qIXsrH-M8Po"}
                //new String[]{"https://media1.tenor.com/m/Dd4iEO6OKPYAAAAd/toji-jjk.gif","https://play-lh.googleusercontent.com/pIA_lXlHoV1DmyPNDtF3Ncz7ARDk7vf9WYPrLwufJkppkWs-eixQ1T14qIXsrH-M8Po","https://www.reddit.com/media?url=https%3A%2F%2Fpreview.redd.it%2Fpost-toji-memes-v0-gqkdeaipyw4e1.jpg%3Fwidth%3D1080%26crop%3Dsmart%26auto%3Dwebp%26s%3D662ecc7213b02ad420bbaf6810ebd6653c817547","https://www.reddit.com/media?url=https%3A%2F%2Fpreview.redd.it%2Fi-turned-luffy-in-the-chopper-crying-meme-v0-vbo3mrx8qcee1.png%3Fwidth%3D640%26crop%3Dsmart%26auto%3Dwebp%26s%3De05b86c2e8b68fe5b0e9210da7ed8a85f19cb8b5","https://i.ytimg.com/vi/66vaPJZnyck/oardefault.jpg?sqp=-oaymwEYCJUDENAFSFqQAgHyq4qpAwcIARUAAIhC&rs=AOn4CLBmt8t2VISrNUmpm2dtjAhPXLg6rg"}

        );

        logger.info("Publishing GameRegistered event for Tic-Tac-Toe (id={})", tttGameId);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                RabbitMQTopology.GAME_REGISTERED_ROUTING_KEY,
                event
        );
    }
}