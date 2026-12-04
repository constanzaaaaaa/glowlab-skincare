package cl.glowlab.ms_pedidos.dto;

import java.math.BigDecimal;
public record PagoDTO(Long pedidoId,Long usuarioId,BigDecimal monto,boolean simularRechazo) {
    public record Respuesta(String estado,Long folioBoleta) {}
}
