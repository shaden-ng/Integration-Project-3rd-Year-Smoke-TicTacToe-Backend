package be.kdg.tictactoeservice.service;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        //eventPublisher.publishGameStarted(savedGame); later

        gameRepository.save(game);

        return game;
    }
}
