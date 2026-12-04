package cl.glowlab.auth_service.dto;

import jakarta.validation.constraints.*;
public record LoginRequestDTO(@NotBlank @Email String email,@NotBlank String password) {}
