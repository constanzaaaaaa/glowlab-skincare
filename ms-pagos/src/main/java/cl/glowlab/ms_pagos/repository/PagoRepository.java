package cl.glowlab.ms_pagos.repository;

import cl.glowlab.ms_pagos.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PagoRepository extends JpaRepository<Pago, Long> {
    Optional<Pago> findByPedidoId(Long pedidoId);
    List<Pago> findByUsuarioId(Long usuarioId);
}
