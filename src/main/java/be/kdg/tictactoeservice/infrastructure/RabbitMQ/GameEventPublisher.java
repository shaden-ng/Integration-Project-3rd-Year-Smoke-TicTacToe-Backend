package be.kdg.tictactoeservice.infrastructure.RabbitMQ;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.config.RabbitMQTopology;
import be.kdg.tictactoeservice.infrastructure.RabbitMQ.events.GameStarted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static be.kdg.tictactoeservice.infrastructure.RabbitMQ.config.RabbitMQTopology.TIC_TAC_TOE_GAME_STARTED;

@Service
public class GameEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private static final Logger logger = LoggerFactory.getLogger(GameEventPublisher.class);
    
    public GameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    public void publishGameStarted(Game game) {
        GameStarted event = new GameStarted(
            game.getId(),
            game.getPlayer1Id(),
            game.getPlayer2Id(),
            game.getGameStatus(),
            game.getStartTime(),
            "tic-tac-toe"
        );
        
        rabbitTemplate.convertAndSend(
                RabbitMQTopology.EXCHANGE_NAME,
                TIC_TAC_TOE_GAME_STARTED,
                event
        );

        logger.info("Published GameStarted event for tic-tac-toe game: {}",
                event.gameId());
    }
}