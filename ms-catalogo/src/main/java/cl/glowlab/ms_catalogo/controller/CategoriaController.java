package cl.glowlab.ms_catalogo.controller;

import cl.glowlab.ms_catalogo.model.*;
import cl.glowlab.ms_catalogo.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/catalogo/categorias")
public class CategoriaController {
    private final CategoriaService service;
    @GetMapping public List<Categoria> listar() { return service.listar(); }
    @GetMapping("/{id}") public Categoria obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Categoria crear(@Valid @RequestBody Categoria categoria) { return service.crear(categoria); }
    @PutMapping("/{id}") public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody Categoria categoria) { return service.actualizar(id,categoria); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) { service.eliminar(id); }

}
