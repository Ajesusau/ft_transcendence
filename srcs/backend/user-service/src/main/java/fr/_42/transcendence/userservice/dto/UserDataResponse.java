package fr._42.transcendence.userservice.dto;

public record UserDataResponse(Long id, String name, String	username, String email, boolean twoFactorEnabled, boolean admin) {
}
