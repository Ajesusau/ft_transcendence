package fr._42.transcendence.userservice.dto;


import org.springframework.http.MediaType;

public record AvatarFileResponse(byte[] bytes, MediaType mediaType) {
}
