package cl.glowlab.ms_usuarios.dto;

import cl.glowlab.ms_usuarios.model.Usuario;
public record UsuarioLoginDTO(Long id, String run, String nombre, String apellidos, String email, String password, Usuario.Rol rol, Usuario.Estado estado) {
    public static UsuarioLoginDTO de(Usuario u) { return new UsuarioLoginDTO(u.getId(),u.getRun(),u.getNombre(),u.getApellidos(),u.getEmail(),u.getPassword(),u.getRol(),u.getEstado()); }
}
