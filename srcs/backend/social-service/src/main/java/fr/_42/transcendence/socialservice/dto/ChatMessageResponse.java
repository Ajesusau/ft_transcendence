package fr._42.transcendence.socialservice.dto;

import java.time.Instant;

public record ChatMessageResponse(Long id, Long senderId, Long recipientId, String content, Instant createdAt) {
}
