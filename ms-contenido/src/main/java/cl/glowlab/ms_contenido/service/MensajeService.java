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
public class MensajeService {
    private final MensajeRepository mensajes;
    public List<Mensaje> listar() { return mensajes.findAll(); }
    public Mensaje crear(Mensaje m) { m.setId(null); m.setFecha(java.time.LocalDate.now()); return mensajes.save(m); }
    public void eliminar(Long id) { mensajes.delete(mensajes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado"))); }
}
