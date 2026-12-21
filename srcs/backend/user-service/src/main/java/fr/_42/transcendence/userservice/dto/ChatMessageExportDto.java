package fr._42.transcendence.userservice.dto;

import java.time.Instant;

public record ChatMessageExportDto(Long id, Long senderId, Long recipientId, String content, Instant createdAt) {
}
