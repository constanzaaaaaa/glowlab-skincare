package cl.glowlab.ms_usuarios.controller;

import cl.glowlab.ms_usuarios.model.*;
import cl.glowlab.ms_usuarios.service.*;
import cl.glowlab.ms_usuarios.dto.ActualizarPerfilDTO;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
import cl.glowlab.ms_usuarios.dto.UsuarioLoginDTO;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    @GetMapping public List<Usuario> listar() { return service.listar(); }
    @GetMapping("/perfil") public Usuario perfil(@RequestHeader("X-Usuario-Id") Long usuarioId) { return service.obtener(usuarioId); }
    @PutMapping("/perfil") public Usuario actualizarPerfil(@RequestHeader("X-Usuario-Id") Long usuarioId,@Valid @RequestBody ActualizarPerfilDTO datos) { return service.actualizarPerfil(usuarioId,datos); }
    @GetMapping("/{id}") public Usuario obtener(@PathVariable Long id) { return service.obtener(id); }
    @GetMapping("/buscar") public Usuario buscar(@RequestParam String email) { return service.buscar(email); }
    @GetMapping("/auth") public UsuarioLoginDTO auth(@RequestParam String email) { return service.autenticar(email); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Usuario crear(@Valid @RequestBody Usuario usuario,@RequestHeader(value="X-Usuario-Rol",required=false) String rol) { return service.crear(usuario,"ADMIN".equals(rol)); }
    @PutMapping("/{id}") public Usuario actualizar(@PathVariable Long id,@Valid @RequestBody Usuario usuario) { return service.actualizar(id,usuario); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
