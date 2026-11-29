package cl.glowlab.ms_contenido.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;
@Data @Entity
public class Mensaje {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=100) private String nombre;
    @NotBlank @Email @Size(max=100) private String correo;
    @NotBlank @Size(max=500) private String comentario;
    @NotNull private LocalDate fecha=LocalDate.now();
}
