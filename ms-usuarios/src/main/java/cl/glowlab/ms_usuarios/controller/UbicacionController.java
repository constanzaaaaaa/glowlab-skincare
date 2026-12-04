package cl.glowlab.ms_usuarios.controller;

import cl.glowlab.ms_usuarios.model.*;
import cl.glowlab.ms_usuarios.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/usuarios")
public class UbicacionController {
    private final UbicacionService service;
    @GetMapping("/regiones") public List<Region> regiones() { return service.regiones(); }
    @GetMapping("/comunas") public List<Comuna> comunas() { return service.comunas(); }
    @GetMapping("/regiones/{id}/comunas") public List<Comuna> comunas(@PathVariable Long id) { return service.comunas(id); }
}
