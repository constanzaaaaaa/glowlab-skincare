package cl.glowlab.ms_contenido.controller;

import cl.glowlab.ms_contenido.model.*;
import cl.glowlab.ms_contenido.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/contenido/mensajes")
public class MensajeController {
    private final MensajeService service;
    @GetMapping public List<Mensaje> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mensaje crear(@Valid @RequestBody Mensaje m) { return service.crear(m); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
