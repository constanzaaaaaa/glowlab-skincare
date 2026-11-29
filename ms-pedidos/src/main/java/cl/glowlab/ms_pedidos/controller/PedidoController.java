package cl.glowlab.ms_pedidos.controller;

import cl.glowlab.ms_pedidos.model.*;
import cl.glowlab.ms_pedidos.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
import cl.glowlab.ms_pedidos.dto.CrearPedidoDTO;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final PedidoService service;
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Pedido crear(@RequestHeader("X-Usuario-Id") Long usuarioId,@Valid @RequestBody CrearPedidoDTO req) { return service.crear(usuarioId,req); }
    @GetMapping public List<Pedido> listar() { return service.listar(); }
    @GetMapping("/usuario/{id}") public List<Pedido> usuario(@PathVariable Long id,@RequestHeader("X-Usuario-Id") Long usuario,@RequestHeader("X-Usuario-Rol") String rol) { verificar(id,usuario,rol,false); return service.porUsuario(id); }
    @GetMapping("/{id}") public Pedido obtener(@PathVariable Long id,@RequestHeader("X-Usuario-Id") Long usuario,@RequestHeader("X-Usuario-Rol") String rol) { Pedido p=service.obtener(id); verificar(p.getUsuarioId(),usuario,rol,true); return p; }
    private void verificar(Long propietario,Long usuario,String rol,boolean vendedor) {
        if(!"ADMIN".equals(rol) && !(vendedor && "VENDEDOR".equals(rol)) && !Objects.equals(propietario,usuario)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
