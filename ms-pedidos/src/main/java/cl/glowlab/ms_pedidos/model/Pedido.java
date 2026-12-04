package cl.glowlab.ms_pedidos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;

@Data @Entity
public class Pedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotNull private Long usuarioId;
    @NotNull private LocalDateTime fechaCreacion=LocalDateTime.now();
    @Column(precision=14,scale=2) private BigDecimal total;
    @Enumerated(EnumType.STRING) private Estado estado=Estado.PENDIENTE;
    private String motivoRechazo;
    private Long folioBoleta;

    private String entregaNombre;
    private String entregaApellidos;
    private String entregaCorreo;
    private String entregaTelefono;
    private String entregaDireccion;
    private String entregaDepartamento;
    private String entregaReferencia;
    private Long entregaRegionId;
    private String entregaRegion;
    private Long entregaComunaId;
    private String entregaComuna;

    @OneToMany(cascade=CascadeType.ALL,fetch=FetchType.EAGER) @JoinColumn(name="pedido_id")
    private java.util.List<PedidoItem> items=new java.util.ArrayList<>();
    public enum Estado { PENDIENTE,PAGADO,RECHAZADO }
}
