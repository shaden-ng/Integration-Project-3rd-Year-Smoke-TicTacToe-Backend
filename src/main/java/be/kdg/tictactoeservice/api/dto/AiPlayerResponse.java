package be.kdg.tictactoeservice.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiPlayerResponse(
        @JsonProperty("game_name")
        String gameName,
        
        @JsonProperty("game_status")
        String gameStatus,
        
        int row,
        int col
) {}