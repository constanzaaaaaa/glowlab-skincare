package cl.glowlab.ms_pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CrearPedidoDTO(
    @NotEmpty List<@Valid Item> items,
    boolean simularRechazo,
    @Valid Entrega entrega
) {
    public CrearPedidoDTO(List<Item> items, boolean simularRechazo) {
        this(items, simularRechazo, null);
    }
    public record Item(@NotNull Long productoId,@NotNull @Min(1) Integer cantidad) {}
    public record Entrega(
        @NotBlank @Size(max=50) String nombre,
        @NotBlank @Size(max=100) String apellidos,
        @NotBlank @Email @Size(max=100) String correo,
        @NotBlank @Size(max=30) String telefono,
        @NotBlank @Size(max=200) String direccion,
        @Size(max=50) String departamento,
        @Size(max=300) String referencia,
        @NotNull Long regionId,
        @NotBlank @Size(max=100) String region,
        @NotNull Long comunaId,
        @NotBlank @Size(max=100) String comuna
    ) {}
}
