package fr._42.transcendence.userservice.dto;

public record UserDTO(String name, String email, String username, String password, String avatarUrl, Long intra42Id) {
    public UserDTO(String name, String email, String username, String password, String avatarUrl) {
        this(name, email, username, password, avatarUrl, null);
    }
}
