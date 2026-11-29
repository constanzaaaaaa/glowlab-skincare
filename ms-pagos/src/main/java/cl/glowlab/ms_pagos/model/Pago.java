package cl.glowlab.ms_pagos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;
@Data @Entity
public class Pago {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(unique=true,nullable=false) private Long pedidoId;
    private Long usuarioId;
    @Column(precision=14,scale=2) private BigDecimal monto;
    private String estado;
    private LocalDateTime fechaPago=LocalDateTime.now();
}
