package cl.glowlab.auth_service.dto;

public record UsuarioDTO(Long id,String run,String nombre,String apellidos,String email,String password,String rol,String estado) {}
