package fr._42.transcendence.socialservice.dto;

import java.time.Instant;

public record ChatConversationResponse(Long otherUserId, String lastMessage, Instant lastMessageAt
) {}
