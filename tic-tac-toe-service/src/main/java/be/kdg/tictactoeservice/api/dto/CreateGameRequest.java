package be.kdg.tictactoeservice.api.dto;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateGameRequest(
        @NotBlank(message = "player1Id is required")
        UUID player1Id,

        UUID player2Id
) {

    public CreateGameRequest {
        if (player1Id != null && player1Id.equals(player2Id)) {
            throw new IllegalArgumentException("Players must be different");
        }
    }
}