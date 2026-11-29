package cl.glowlab.ms_contenido.repository;

import cl.glowlab.ms_contenido.model.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ArticuloRepository extends JpaRepository<Articulo, Long> {
    Optional<Articulo> findBySlug(String slug);
}
