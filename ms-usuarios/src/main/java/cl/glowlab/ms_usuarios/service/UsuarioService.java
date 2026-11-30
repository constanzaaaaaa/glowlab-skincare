package cl.glowlab.ms_usuarios.service;

import cl.glowlab.ms_usuarios.model.*;
import cl.glowlab.ms_usuarios.repository.*;
import cl.glowlab.ms_usuarios.dto.ActualizarPerfilDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import cl.glowlab.ms_usuarios.dto.UsuarioLoginDTO;

@Service @RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final ComunaRepository comunas;
    private final PasswordEncoder encoder;
    public List<Usuario> listar() { return usuarios.findAll(); }
    public Usuario obtener(Long id) { return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public Usuario buscar(String email) { return usuarios.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public UsuarioLoginDTO autenticar(String email) { return UsuarioLoginDTO.de(buscar(email)); }
    @Transactional public Usuario crear(Usuario u,boolean admin) {
        u.setId(null);
        if(!admin) { u.setRol(Usuario.Rol.CLIENTE); u.setEstado(Usuario.Estado.ACTIVO); }
        clave(u,null); return guardar(u);
    }
    @Transactional public Usuario actualizar(Long id,Usuario u) { Usuario anterior=obtener(id); u.setId(id); clave(u,anterior.getPassword()); return guardar(u); }
    @Transactional public Usuario actualizarPerfil(Long id, ActualizarPerfilDTO datos) {
        Usuario usuario=obtener(id);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setDireccion(datos.direccion().trim());
        return usuarios.save(usuario);
    }
    private void clave(Usuario u,String anterior) {
        if(u.getPassword()==null || u.getPassword().isBlank()) { if(anterior==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contrasena requerida"); u.setPassword(anterior); return; }
        int longitud=u.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        if(longitud<4 || longitud>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contrasena invalida");
        u.setPassword(encoder.encode(u.getPassword()));
    }
    private Usuario guardar(Usuario u) {
        u.setEmail(u.getEmail().trim().toLowerCase(Locale.ROOT)); u.setRun(u.getRun().toUpperCase(Locale.ROOT));
        var comuna=comunas.findById(u.getComunaId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Comuna invalida"));
        if(!Objects.equals(comuna.getRegionId(),u.getRegionId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Comuna no pertenece a la region");
        usuarios.findByEmailIgnoreCase(u.getEmail()).filter(x -> !Objects.equals(x.getId(),u.getId())).ifPresent(x -> { throw new ResponseStatusException(HttpStatus.CONFLICT,"Correo duplicado"); });
        usuarios.findByRunIgnoreCase(u.getRun()).filter(x -> !Objects.equals(x.getId(),u.getId())).ifPresent(x -> { throw new ResponseStatusException(HttpStatus.CONFLICT,"RUN duplicado"); });
        return usuarios.save(u);
    }
    @Transactional public void eliminar(Long id) { usuarios.delete(obtener(id)); }
}
