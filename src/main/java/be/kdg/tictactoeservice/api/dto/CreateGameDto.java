package be.kdg.tictactoeservice.api.dto;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateGameDto(
        @NotNull(message = "player1Id is required")
        UUID player1Id,

        UUID player2Id
) {

    public CreateGameDto {
        if (player1Id != null && player1Id.equals(player2Id)) {
            throw new IllegalArgumentException("Players must be different");
        }
    }
}
//TODO might delete this since games should be created from platform?