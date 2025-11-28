package be.kdg.tictactoeservice.infrastructure.RabbitMQ.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String EXCHANGE_NAME = "game-platform-exchange";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    public static final String TIC_TAC_TOE_GAME_STARTED = "tic-tac-toe.game.started";


}
