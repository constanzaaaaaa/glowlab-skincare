package cl.glowlab.ms_contenido.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;
@Data @Entity
public class Articulo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(unique=true) private String slug;
    @NotBlank @Size(max=150) private String titulo;
    @NotBlank @Size(max=300) private String resumen;
    @NotBlank @Column(columnDefinition="LONGTEXT") private String contenido;
    private String imagen;
    @NotNull private LocalDate fecha=LocalDate.now();
}
