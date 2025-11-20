package be.kdg.tictactoeservice.api.dto;
import jakarta.validation.constraints.NotBlank;

public record CreateGameRequest(
        @NotBlank(message = "player1Id is required")
        String player1Id,

        String player2Id
) {

    public CreateGameRequest {
        if (player1Id != null && player1Id.equals(player2Id)) {
            throw new IllegalArgumentException("Players must be different");
        }
    }
}