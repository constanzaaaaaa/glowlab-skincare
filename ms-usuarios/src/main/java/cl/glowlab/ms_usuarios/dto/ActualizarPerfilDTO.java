package cl.glowlab.ms_usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilDTO(
    @NotBlank @Size(max=50) String nombre,
    @NotBlank @Size(max=100) String apellidos,
    @NotBlank @Size(max=300) String direccion
) {}
