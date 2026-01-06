package be.kdg.tictactoeservice.infrastructure.RabbitMQ.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String EXCHANGE_NAME = "game-platform-exchange";

    public static final String START_GAME_REQUEST_QUEUE = "tictactoe.game.start";
    public static final String GAME_CANCELED_QUEUE = "lobby.game.cancel";

    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    public static final String START_GAME_REQUEST_ROUTING_KEY = "lobby.game.start";
    public static final String GAME_STARTED_ROUTING_KEY = "game.started";
    public static final String GAME_FINISHED_ROUTING_KEY = "game.finished";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    Queue startGameRequestQueue() {
        return QueueBuilder.durable(START_GAME_REQUEST_QUEUE).build();
    }

    @Bean
    Queue gameCanceledQueue() {
        return QueueBuilder.durable(GAME_CANCELED_QUEUE).build();
    }

    @Bean
    Binding bindStartRequest(Queue startGameRequestQueue, TopicExchange exchange) {
        return BindingBuilder.bind(startGameRequestQueue)
                .to(exchange)
                .with(START_GAME_REQUEST_ROUTING_KEY);
    }

    @Bean
    Binding bindGameCanceled(Queue gameCanceledQueue, TopicExchange exchange) {
        return BindingBuilder.bind(gameCanceledQueue)
                .to(exchange)
                .with(GAME_CANCELED_QUEUE);
    }
}