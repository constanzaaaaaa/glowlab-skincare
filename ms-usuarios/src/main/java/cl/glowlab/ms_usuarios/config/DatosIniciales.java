package cl.glowlab.ms_usuarios.config;

import cl.glowlab.ms_usuarios.model.*;
import cl.glowlab.ms_usuarios.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
@Component @RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {
    private final RegionRepository regiones;
    private final ComunaRepository comunas;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    @Value("${GLOWLAB_DEMO_PASSWORD:}") private String demoPassword;
    public void run(String... args) {
        if(regiones.count()==0 && comunas.count()==0) {
            Map<Integer,Long> ids=new HashMap<>();
            ids.put(1,region("Region Metropolitana"));
            ids.put(2,region("Valparaiso"));
            ids.put(3,region("Biobio"));
            comuna(ids.get(1),"Santiago");
            comuna(ids.get(1),"Providencia");
            comuna(ids.get(1),"Maipu");
            comuna(ids.get(2),"Valparaiso");
            comuna(ids.get(2),"Vina del Mar");
            comuna(ids.get(3),"Concepcion");
            comuna(ids.get(3),"Talcahuano");
        }
        if(!demoPassword.isBlank() && usuarios.count()==0) {
            usuario("123456785","Admin","Glowlab","admin@gmail.com","1990-01-01","Region Metropolitana","Santiago","Av. Principal 123",Usuario.Rol.ADMIN);
            usuario("987654325","Vendedor","Glowlab","vendedor@gmail.com","1992-05-14","Region Metropolitana","Providencia","Calle Venta 456",Usuario.Rol.VENDEDOR);
            usuario("112223339","Camila","Soto Perez","camila@gmail.com","1998-03-22","Valparaiso","Valparaiso","Los Aromos 789",Usuario.Rol.CLIENTE);
            usuario("201113334","Diego","Fernandez Rojas","diego@duoc.cl","2001-11-09","Biobio","Concepcion","Las Rosas 321",Usuario.Rol.CLIENTE);
        }
    }
    private Long region(String nombre) { Region r=new Region(); r.setNombre(nombre); return regiones.save(r).getId(); }
    private void comuna(Long id,String nombre) { Comuna c=new Comuna(); c.setRegionId(id); c.setNombre(nombre); comunas.save(c); }
    private void usuario(String run,String nombre,String apellidos,String email,String fecha,String region,String comuna,String direccion,Usuario.Rol rol) {
        Long r=regiones.findAll().stream().filter(x->x.getNombre().equals(region)).findFirst().orElseThrow().getId();
        Long c=comunas.findByRegionId(r).stream().filter(x->x.getNombre().equals(comuna)).findFirst().orElseThrow().getId();
        Usuario u=new Usuario(); u.setRun(run); u.setNombre(nombre); u.setApellidos(apellidos); u.setEmail(email); u.setPassword(encoder.encode(demoPassword)); u.setFechaNacimiento(LocalDate.parse(fecha)); u.setRegionId(r); u.setComunaId(c); u.setDireccion(direccion); u.setRol(rol); usuarios.save(u);
    }
}
