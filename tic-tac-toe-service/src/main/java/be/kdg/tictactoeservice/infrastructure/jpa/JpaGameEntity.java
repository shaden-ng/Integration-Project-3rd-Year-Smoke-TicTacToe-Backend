package be.kdg.tictactoeservice.infrastructure.jpa;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameStatus;
import be.kdg.tictactoeservice.domain.Symbol;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "games")
public class JpaGameEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID player1Id;

    @Column
    private UUID player2Id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GameStatus gameStatus;

    @Column(nullable = false)
    private Symbol currentTurn;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column(nullable = false, length = 9)
    private String boardState;

    public JpaGameEntity() {

    }
    public JpaGameEntity(UUID id, UUID player1Id, UUID player2Id, GameStatus gameStatus,
                         Symbol currentTurn, LocalDateTime startTime, String boardState) {
        this.id = id;
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.gameStatus = gameStatus;
        this.currentTurn = currentTurn;
        this.startTime = startTime;
        this.boardState = boardState;
    }

    public static JpaGameEntity fromDomain(Game game) {

        //TODO Maybe with an encode methode we can use a stringubilder to return state of board
        String boardState = "[]";

        JpaGameEntity entity = new JpaGameEntity(
                game.getId(),
                game.getPlayer1Id(),
                game.getPlayer2Id() != null ? game.getPlayer2Id() : null,
                game.getGameStatus(),
                game.getCurrentTurn(),
                game.getStartTime(),
                boardState
        );

        entity.setEndTime(game.getEndTime());

        return entity;
    }

    public Game toDomain() {

        Game game = new Game(player1Id, player2Id);

        if (gameStatus != game.getGameStatus()) {
            game.changeGameStatus(gameStatus);
        }

        return game;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}