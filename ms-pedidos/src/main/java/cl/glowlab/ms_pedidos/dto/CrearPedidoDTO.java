package cl.glowlab.ms_pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record CrearPedidoDTO(@NotEmpty List<@Valid Item> items, boolean simularRechazo) {
    public record Item(@NotNull Long productoId,@NotNull @Min(1) Integer cantidad) {}
}
