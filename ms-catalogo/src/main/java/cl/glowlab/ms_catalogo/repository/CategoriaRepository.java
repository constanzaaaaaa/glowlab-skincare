package cl.glowlab.ms_catalogo.repository;

import cl.glowlab.ms_catalogo.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

}
