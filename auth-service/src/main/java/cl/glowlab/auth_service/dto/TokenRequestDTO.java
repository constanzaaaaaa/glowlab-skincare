package cl.glowlab.auth_service.dto;
import jakarta.validation.constraints.NotBlank;
public record TokenRequestDTO(@NotBlank String token) {}
