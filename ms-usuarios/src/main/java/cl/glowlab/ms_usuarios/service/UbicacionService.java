package cl.glowlab.ms_usuarios.service;

import cl.glowlab.ms_usuarios.model.*;
import cl.glowlab.ms_usuarios.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
@Service @RequiredArgsConstructor
public class UbicacionService {
    private final RegionRepository regiones;
    private final ComunaRepository comunas;
    public List<Region> regiones() { return regiones.findAll(); }
    public List<Comuna> comunas() { return comunas.findAll(); }
    public List<Comuna> comunas(Long id) { return comunas.findByRegionId(id); }
}
