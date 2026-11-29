package cl.glowlab.ms_catalogo.service;

import cl.glowlab.ms_catalogo.model.*;
import cl.glowlab.ms_catalogo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
@Service @RequiredArgsConstructor
public class CategoriaService {
    private final CategoriaRepository repository;
    private final ProductoRepository productos;
    public List<Categoria> listar() { return repository.findAll(); }
    public Categoria obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    @Transactional public Categoria guardar(Categoria categoria) {  return repository.save(categoria); }
    @Transactional public Categoria crear(Categoria categoria) { categoria.setId(null); return guardar(categoria); }
    @Transactional public Categoria actualizar(Long id, Categoria categoria) { obtener(id); categoria.setId(id); return guardar(categoria); }
    @Transactional public void eliminar(Long id) { if(productos.existsByCategoriaId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Categoria con productos"); repository.delete(obtener(id)); }

}
