package cl.glowlab.ms_contenido.service;

import cl.glowlab.ms_contenido.model.*;
import cl.glowlab.ms_contenido.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
@Service @RequiredArgsConstructor
public class ArticuloService {
    private final ArticuloRepository articulos;
    public List<Articulo> listar() { return articulos.findAll(); }
    public Articulo obtener(String slug) { return articulos.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
}
