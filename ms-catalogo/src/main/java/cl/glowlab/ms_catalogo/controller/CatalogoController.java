package cl.glowlab.ms_catalogo.controller;

import cl.glowlab.ms_catalogo.model.*;
import cl.glowlab.ms_catalogo.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
import cl.glowlab.ms_catalogo.dto.StockItemDTO;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/catalogo/productos")
public class CatalogoController {
    private final CatalogoService service;
    @GetMapping public List<Producto> listar(@RequestParam(defaultValue="true") boolean soloActivos) { return service.listar(soloActivos); }
    @GetMapping("/{id}") public Producto obtener(@PathVariable Long id) { return service.obtener(id); }
    @GetMapping("/codigo/{codigo}") public Producto codigo(@PathVariable String codigo) { return service.porCodigo(codigo); }
    @GetMapping("/criticos") public List<Producto> criticos() { return service.criticos(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Producto crear(@Valid @RequestBody Producto p) { return service.crear(p); }
    @PutMapping("/{id}") public Producto actualizar(@PathVariable Long id,@Valid @RequestBody Producto p) { return service.actualizar(id,p); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) { service.eliminar(id); }
    @PostMapping("/descontar-stock") @ResponseStatus(HttpStatus.NO_CONTENT) public void descontar(@Valid @RequestBody List<@Valid StockItemDTO> items) { service.descontarStock(items); }
}
