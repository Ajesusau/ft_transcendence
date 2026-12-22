package fr._42.transcendence.userservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TwoFactorRequest(
        @NotNull @Min(0) @Max(999999) Integer code
) {}