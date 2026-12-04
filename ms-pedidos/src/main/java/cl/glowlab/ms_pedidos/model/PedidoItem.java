package cl.glowlab.ms_pedidos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data @Entity
public class PedidoItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long productoId;
    private String codigo;
    private String nombre;
    private Integer cantidad;
    @Column(precision=14,scale=2) private BigDecimal precioUnitario;
    private String oferta;
    @Column(precision=14,scale=2) private BigDecimal descuento;
    @Column(precision=14,scale=2) private BigDecimal subtotal;
}
