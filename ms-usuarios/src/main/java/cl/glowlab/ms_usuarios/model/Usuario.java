package cl.glowlab.ms_usuarios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;
import java.math.BigDecimal;
@Data @Entity
public class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(min=7,max=9) @Pattern(regexp="[0-9]{6,8}[0-9Kk]") @Column(unique=true,nullable=false) private String run;
    @NotBlank @Size(max=50) private String nombre;
    @NotBlank @Size(max=100) private String apellidos;
    @NotBlank @Email @Size(max=100) @Pattern(regexp="(?i).+@(duoc[.]cl|profesor[.]duoc[.]cl|gmail[.]com)") @Column(unique=true,nullable=false) private String email;
    @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    @Column(nullable=false) private String password;
    private LocalDate fechaNacimiento;
    @NotNull private Long regionId;
    @NotNull private Long comunaId;
    @NotBlank @Size(max=300) private String direccion;
    @NotNull @Enumerated(EnumType.STRING) private Rol rol=Rol.CLIENTE;
    @NotNull @Enumerated(EnumType.STRING) private Estado estado=Estado.ACTIVO;
    public enum Rol { ADMIN, VENDEDOR, CLIENTE }
    public enum Estado { ACTIVO, INACTIVO }
}
