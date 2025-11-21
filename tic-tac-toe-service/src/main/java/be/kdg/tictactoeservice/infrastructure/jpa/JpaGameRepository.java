package be.kdg.tictactoeservice.infrastructure.jpa;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGameRepository implements GameRepository {

    @Override
    public Game save(Game game) {
        return null;//will become jpaRepository.save(...)
    }

    @Override
    public Optional<Game> findById(UUID id) {
        return Optional.empty();
    }
}
