package cl.glowlab.ms_pagos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record PagoRequestDTO(@NotNull Long pedidoId,@NotNull Long usuarioId,@NotNull @DecimalMin("0.0") BigDecimal monto,boolean simularRechazo) {}
