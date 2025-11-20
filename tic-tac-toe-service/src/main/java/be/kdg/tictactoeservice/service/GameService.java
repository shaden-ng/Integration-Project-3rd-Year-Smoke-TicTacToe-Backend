package be.kdg.tictactoeservice.service;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Transactional
    public Game createGame(String player1Id, String player2Id) {

        Game game = new Game(player1Id, player2Id);

        //eventPublisher.publishGameStarted(savedGame);

        return gameRepository.save(game);
    }
}
