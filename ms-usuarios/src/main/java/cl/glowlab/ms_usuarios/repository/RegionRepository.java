package cl.glowlab.ms_usuarios.repository;

import cl.glowlab.ms_usuarios.model.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RegionRepository extends JpaRepository<Region, Long> {

}
