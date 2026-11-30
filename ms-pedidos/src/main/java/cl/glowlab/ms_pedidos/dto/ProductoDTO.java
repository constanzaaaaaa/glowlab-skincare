package cl.glowlab.ms_pedidos.dto;

import java.math.BigDecimal;
public record ProductoDTO(
    Long id,String codigo,String nombre,BigDecimal precio,Integer stock,String estado,
    String ofertaTipo,Integer descuentoPorcentaje
) {}
