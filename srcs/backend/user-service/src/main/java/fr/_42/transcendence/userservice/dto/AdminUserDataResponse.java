package fr._42.transcendence.userservice.dto;

public record AdminUserDataResponse(Long id, String name, String username, String email, String avatarUrl, boolean twoFactor, boolean admin) {
}
