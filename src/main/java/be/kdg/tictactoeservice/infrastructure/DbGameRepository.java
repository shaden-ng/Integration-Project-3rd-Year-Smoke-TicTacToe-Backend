package be.kdg.tictactoeservice.infrastructure;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameRepository;
import be.kdg.tictactoeservice.infrastructure.jpa.JpaGameEntity;
import be.kdg.tictactoeservice.infrastructure.jpa.JpaGameRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbGameRepository implements GameRepository {

    private final JpaGameRepository jpaGameRepository;

    DbGameRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }


    @Override
    public void save(Game game) {
        JpaGameEntity jpaGameEntity = JpaGameEntity.fromDomain(game);
        this.jpaGameRepository.save(jpaGameEntity);
    }

    @Override
    public Optional<Game> findById(UUID id) {
        return this.jpaGameRepository.findById(id)
                .map(JpaGameEntity::toDomain);
    }

    @Override
    public List<Game> findAll() {
        return jpaGameRepository.findAll()
                .stream()
                .map(JpaGameEntity::toDomain)
                .toList();
    }

}
