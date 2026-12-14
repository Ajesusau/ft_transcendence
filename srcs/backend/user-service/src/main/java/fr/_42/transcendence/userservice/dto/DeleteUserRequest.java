package fr._42.transcendence.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record DeleteUserRequest(
        @NotBlank String confirmation) {
}
