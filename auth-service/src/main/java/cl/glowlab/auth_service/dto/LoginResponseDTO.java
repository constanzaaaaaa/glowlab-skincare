package cl.glowlab.auth_service.dto;

public record LoginResponseDTO(String token,String tipo,UsuarioPublico usuario) {
    public record UsuarioPublico(Long id,String run,String nombre,String apellidos,String email,String rol,String estado) {}
}
