package fr._42.transcendence.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeUserPasswordRequest(
        @NotBlank @Size(min = 8, max = 100) String currentPassword,
        @NotBlank @Size(min = 8, max = 100) String newPassword) {
}
