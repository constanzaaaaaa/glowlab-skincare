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
import cl.glowlab.ms_catalogo.dto.StockItemDTO;
@Service @RequiredArgsConstructor
public class CatalogoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    public List<Producto> listar(boolean soloActivos) { return soloActivos ? productos.findByEstado(Producto.Estado.ACTIVO) : productos.findAll(); }
    public Producto obtener(Long id) { return productos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public Producto porCodigo(String codigo) { return productos.findByCodigo(codigo).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado")); }
    public List<Producto> criticos() { return productos.findAll().stream().filter(Producto::isCritico).toList(); }
    @Transactional public Producto guardar(Producto p) {
        if (!categorias.existsById(p.getCategoriaId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Categoria no encontrada");
        productos.findByCodigo(p.getCodigo()).filter(x -> !Objects.equals(x.getId(),p.getId())).ifPresent(x -> { throw new ResponseStatusException(HttpStatus.CONFLICT,"Codigo duplicado"); });
        return productos.save(p);
    }
    @Transactional public Producto crear(Producto p) { p.setId(null); return guardar(p); }
    @Transactional public Producto actualizar(Long id,Producto p) { obtener(id); p.setId(id); return guardar(p); }
    @Transactional public void eliminar(Long id) { productos.delete(obtener(id)); }
    @Transactional public void descontarStock(List<StockItemDTO> items) {
        Map<Long,Integer> cantidades = new TreeMap<>();
        for (var item:items) cantidades.merge(item.productoId(),item.cantidad(),Math::addExact);
        for (var item:cantidades.entrySet()) {
            Producto p=productos.bloquear(item.getKey()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado"));
            if(p.getEstado()!=Producto.Estado.ACTIVO || p.getStock()<item.getValue()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente");
            p.setStock(p.getStock()-item.getValue());
        }
    }
}
