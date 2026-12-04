package cl.glowlab.auth_service.client;

import cl.glowlab.auth_service.dto.UsuarioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-usuarios")
public interface UsuarioClient {
    @GetMapping("/api/v1/usuarios/auth") UsuarioDTO buscar(@RequestParam("email") String email);
}
