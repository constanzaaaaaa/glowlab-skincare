package cl.glowlab.ms_catalogo.dto;

import jakarta.validation.constraints.*;
public record StockItemDTO(@NotNull Long productoId, @NotNull @Min(1) Integer cantidad) {}
