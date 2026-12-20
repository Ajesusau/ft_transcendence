package fr._42.transcendence.socialservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatMessageRequest(
        @NotNull Long recipientId,
        @NotBlank @Size(max = 255) String content
){}
