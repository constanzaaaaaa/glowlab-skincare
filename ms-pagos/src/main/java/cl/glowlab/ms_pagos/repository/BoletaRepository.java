package cl.glowlab.ms_pagos.repository;

import cl.glowlab.ms_pagos.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    Optional<Boleta> findByPedidoId(Long pedidoId);
}
