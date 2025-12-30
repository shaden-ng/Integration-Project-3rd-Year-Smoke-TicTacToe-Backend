package be.kdg.tictactoeservice.infrastructure.jpa;

import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.domain.GameStatus;
import be.kdg.tictactoeservice.domain.Symbol;
import jakarta.persistence.*;
import lombok.Setter;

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

    @Column
    private UUID lobbyId;

    @Column
    private String player1Name;

    @Column
    private String player2Name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GameStatus gameStatus;

    @Column(nullable = false)
    private Symbol currentTurn;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Setter
    @Column
    private LocalDateTime endTime;

    @Column(nullable = false, length = 9)
    private String boardState;

    public JpaGameEntity() {}

    public JpaGameEntity(UUID id, UUID player1Id, UUID player2Id, UUID lobbyId,
                         String player1Name, String player2Name,
                         GameStatus gameStatus, Symbol currentTurn,
                         LocalDateTime startTime, String boardState) {
        this.id = id;
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.lobbyId = lobbyId;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.gameStatus = gameStatus;
        this.currentTurn = currentTurn;
        this.startTime = startTime;
        this.boardState = boardState;
    }

    public static JpaGameEntity fromDomain(Game game) {
        String boardState = game.getGameBoard().encodeBoardState();

        JpaGameEntity entity = new JpaGameEntity(
                game.getId(),
                game.getPlayer1Id(),
                game.getPlayer2Id(),
                game.getLobbyId(),
                game.getPlayer1Name(),
                game.getPlayer2Name(),
                game.getGameStatus(),
                game.getCurrentTurn(),
                game.getStartTime(),
                boardState
        );

        entity.setEndTime(game.getEndTime());
        return entity;
    }

    public Game toDomain() {
        return new Game(
                id,
                player1Id,
                player2Id,
                lobbyId,
                player1Name,
                player2Name,
                gameStatus,
                currentTurn,
                startTime,
                endTime,
                boardState
        );
    }

}
