package fr._42.transcendence.socialservice.dto;

import fr._42.transcendence.socialservice.entity.FriendshipStatus;

public record FriendshipExportDto(Long id, Long requesterId, Long addresseeId, FriendshipStatus status) {
}
