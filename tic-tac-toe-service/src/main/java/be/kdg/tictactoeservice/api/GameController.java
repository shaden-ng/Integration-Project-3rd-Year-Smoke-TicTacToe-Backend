package be.kdg.tictactoeservice.api;

import be.kdg.tictactoeservice.api.dto.CreateGameRequest;
import be.kdg.tictactoeservice.api.dto.GameDto;
import be.kdg.tictactoeservice.domain.Game;
import be.kdg.tictactoeservice.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public ResponseEntity<GameDto> createGame(@RequestBody CreateGameRequest request) {
        Game game = gameService.createGame(request.player1Id(), request.player2Id());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GameDto.from(game));
    }
}