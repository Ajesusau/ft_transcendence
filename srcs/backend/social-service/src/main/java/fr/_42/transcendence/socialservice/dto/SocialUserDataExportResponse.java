package fr._42.transcendence.socialservice.dto;

import java.util.List;

public record SocialUserDataExportResponse(
        List<FriendshipExportDto> friendships,
        List<ChatMessageResponse> chatMessages
) {
}
