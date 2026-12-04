package cl.glowlab.ms_contenido.controller;

import cl.glowlab.ms_contenido.model.*;
import cl.glowlab.ms_contenido.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/contenido/articulos")
public class ArticuloController {
    private final ArticuloService service;
    @GetMapping public List<Articulo> listar() { return service.listar(); }
    @GetMapping("/{slug}") public Articulo obtener(@PathVariable String slug) { return service.obtener(slug); }
}
