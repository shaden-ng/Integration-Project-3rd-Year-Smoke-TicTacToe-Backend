package be.kdg.tictactoeservice.infrastructure.RabbitMQ.events;

public enum GameEventType {
    GAME_REGISTERED,
    GAME_UNREGISTERED,
    GAME_STARTED,
    GAME_FINISHED
}