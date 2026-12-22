package fr._42.transcendence.userservice.dto;

import fr._42.transcendence.userservice.entity.UserRole;

public record AdminUserDataResponse(Long id, String name, String username, String email, String avatarUrl, boolean twoFactor, UserRole role) {
}
