package be.kdg.tictactoeservice.service;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }


    public Game createGame(UUID player1Id, UUID player2Id) {

        Game game = new Game(player1Id, player2Id);

        // TODO: publish event to RabbitMQ
        //eventPublisher.publishGameStarted(savedGame); later

        gameRepository.save(game);

        return game;
    }

    //TODO later gameId probably with custom exception?
    public Game findById(UUID gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow();
    }

    public List<Game> findAll() {
        return gameRepository.findAll();
    }

}
