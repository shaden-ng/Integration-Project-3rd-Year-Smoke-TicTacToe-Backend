package be.kdg.tictactoeservice.api.dto;

public record GameAchievementDto(
        String name,
        String description,
        String iconUrl,
        int pointsReward,
        String criteriaType,
        String criteriaConfig,
        boolean requiresProgress
) {
}