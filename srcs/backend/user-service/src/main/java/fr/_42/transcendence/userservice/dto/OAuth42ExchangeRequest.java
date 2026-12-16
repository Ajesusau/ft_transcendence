package fr._42.transcendence.userservice.dto;

import jakarta.validation.constraints.NotBlank;

public record OAuth42ExchangeRequest(
    @NotBlank String ticket
){}
