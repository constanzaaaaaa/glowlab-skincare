package cl.glowlab.ms_pagos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;
@Data @Entity
public class Boleta {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(unique=true,nullable=false) private Long pedidoId;
    private Long pagoId;
    private Long usuarioId;
    @Column(precision=14,scale=2) private BigDecimal neto;
    @Column(precision=14,scale=2) private BigDecimal iva;
    @Column(precision=14,scale=2) private BigDecimal total;
    public Long getFolio() { return getId(); }
}
