package cl.glowlab.ms_usuarios.repository;

import cl.glowlab.ms_usuarios.model.Comuna;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ComunaRepository extends JpaRepository<Comuna, Long> {
    List<Comuna> findByRegionId(Long regionId);
}
