package be.kdg.tictactoeservice.api;

import be.kdg.tictactoeservice.api.dto.CreateGameDto;
import be.kdg.tictactoeservice.api.dto.GameDto;
import be.kdg.tictactoeservice.api.dto.MakeMoveRequest;
import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.application.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // TODO Deprecated method (delete soon)
    @PostMapping
    public ResponseEntity<GameDto> createGame(@RequestBody CreateGameDto createGameDto) {
        final Game game = gameService.createGameWithoutLobby(createGameDto.player1Id(), createGameDto.player2Id());
        final GameDto dto = GameDto.from(game);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameDto> findById(@PathVariable final UUID id) {

        final Game game = gameService.findById(id);

        return ResponseEntity.ok(GameDto.from(game));
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> findAll() {

        List<Game> games = gameService.findAll();

        List<GameDto> gameDtos = games.stream()
                .map(GameDto::from)
                .toList();

        return ResponseEntity.ok(gameDtos);
    }

    @PostMapping("/{gameId}/moves")
    public ResponseEntity<GameDto> makeMove(
            @PathVariable UUID gameId,
            @Valid @RequestBody MakeMoveRequest request) {

        final Game game = gameService.makeMove(
                gameId,
                request.playerId(),
                request.row(),
                request.column()
        );

        final GameDto dto = GameDto.from(game);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{gameId}/ai-move")
    public ResponseEntity<GameDto> makeAiMove(@PathVariable UUID gameId) {
        final Game game = gameService.makeAiMove(gameId);
        final GameDto dto = GameDto.from(game);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{gameId}/cancel")
    public ResponseEntity<GameDto> cancelGame(@PathVariable UUID gameId) {
        Game game = gameService.cancelGame(gameId);
        GameDto dto = GameDto.from(game);
        return ResponseEntity.ok(dto);
    }

}