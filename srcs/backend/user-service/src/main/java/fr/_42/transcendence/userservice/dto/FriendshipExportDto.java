package fr._42.transcendence.userservice.dto;

public record FriendshipExportDto(Long id, Long requesterId, Long addresseeId, String status) {
}
