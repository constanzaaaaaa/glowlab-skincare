package cl.glowlab.ms_pedidos.client;

import cl.glowlab.ms_pedidos.dto.*;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="ms-catalogo")
public interface CatalogoClient {
    @GetMapping("/api/v1/catalogo/productos/{id}") ProductoDTO obtener(@PathVariable("id") Long id);
    @PostMapping("/api/v1/catalogo/productos/descontar-stock") void descontar(@RequestBody List<CrearPedidoDTO.Item> items);
}
