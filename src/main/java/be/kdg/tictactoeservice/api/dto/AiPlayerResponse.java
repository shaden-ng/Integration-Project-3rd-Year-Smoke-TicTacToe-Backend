package be.kdg.tictactoeservice.api.dto;

public record AiPlayerResponse(

        String gameName,

        String gameStatus,

        int row,
        int col
) {}