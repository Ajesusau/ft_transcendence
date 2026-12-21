package fr._42.transcendence.userservice.dto;

import fr._42.transcendence.userservice.entity.UserRole;

import java.util.List;

public record UserDataResponse(
        Long id,
        String name,
        String username,
        String email,
        boolean twoFactorEnabled,
        UserRole role,
        List<FriendshipExportDto> friendships,
        List<ChatMessageExportDto> chatMessages,
        List<TournamentExportDto> tournaments,
        List<TournamentPositionExportDto> tournamentPositions
) {
}
