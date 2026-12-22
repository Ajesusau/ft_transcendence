package fr._42.transcendence.userservice.dto;

import java.util.List;

public record SocialUserDataExportResponse(
        List<FriendshipExportDto> friendships,
        List<ChatMessageExportDto> chatMessages
) {
}
