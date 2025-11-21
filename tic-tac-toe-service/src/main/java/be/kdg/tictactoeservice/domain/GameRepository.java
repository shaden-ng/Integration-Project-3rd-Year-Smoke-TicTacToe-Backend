package be.kdg.tictactoeservice.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameRepository {
    Game save(Game game);
    Optional<Game> findById(UUID id);
}