package cl.glowlab.ms_catalogo.repository;

import cl.glowlab.ms_catalogo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import jakarta.persistence.LockModeType;
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    List<Producto> findByEstado(Producto.Estado estado);
    boolean existsByCategoriaId(Long categoriaId);
    @org.springframework.data.jpa.repository.Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Producto p where p.id = :id")
    Optional<Producto> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
}
