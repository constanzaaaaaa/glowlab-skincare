package cl.glowlab.ms_catalogo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data @Entity
public class Producto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(min=3,max=100) @Column(nullable=false,unique=true) private String codigo;
    @NotBlank @Size(max=100) private String nombre;
    @Size(max=500) private String descripcion;
    @NotNull @DecimalMin("0.0") @Column(precision=14,scale=2) private BigDecimal precio;
    @NotNull @Min(0) private Integer stock;
    @Min(0) private Integer stockCritico;
    @NotNull private Long categoriaId;
    @Column(columnDefinition="LONGTEXT") private String imagen;
    @NotNull @Enumerated(EnumType.STRING) private Estado estado=Estado.ACTIVO;
    private String ofertaTipo="ninguna";
    private Integer descuentoPorcentaje=0;
    public enum Estado { ACTIVO, INACTIVO }
    public boolean isCritico() { return stockCritico != null && stock != null && stock <= stockCritico; }
}
