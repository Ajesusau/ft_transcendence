package fr._42.transcendence.userservice.dto;

import fr._42.transcendence.userservice.entity.UserRole;

public record UserDataResponse(Long id, String name, String	username, String email, boolean twoFactorEnabled, UserRole role) {
}
