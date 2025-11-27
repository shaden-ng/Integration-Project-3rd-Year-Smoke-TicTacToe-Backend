package be.kdg.tictactoeservice.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MakeMoveRequest(
        @NotNull(message = "playerId is required")
        UUID playerId,
        
        @NotNull(message = "row is required")
        @Min(value = 0, message = "row must be between 0 and 2")
        @Max(value = 2, message = "row must be between 0 and 2")
        Integer row,
        
        @NotNull(message = "column is required")
        @Min(value = 0, message = "column must be between 0 and 2")
        @Max(value = 2, message = "column must be between 0 and 2")
        Integer column
) {
}