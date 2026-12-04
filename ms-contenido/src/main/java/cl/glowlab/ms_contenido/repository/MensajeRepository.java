package cl.glowlab.ms_contenido.repository;

import cl.glowlab.ms_contenido.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

}
