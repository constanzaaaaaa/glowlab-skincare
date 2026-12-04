package cl.glowlab.ms_usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import java.util.Arrays;
import java.util.Map;
import cl.glowlab.ms_usuarios.config.DatosIniciales;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MsUsuariosApplication {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains(DatosIniciales.RESET_DEMO_ARG)) {
            // Mantenimiento local: sin servidor HTTP ni registro en Eureka.
            SpringApplication app = new SpringApplication(MsUsuariosApplication.class);
            app.setWebApplicationType(WebApplicationType.NONE);
            app.setDefaultProperties(Map.of("eureka.client.enabled", "false",
                "spring.cloud.discovery.enabled", "false"));
            try (var context = app.run(args)) {
                // El CommandLineRunner termina antes de cerrar el contexto.
            }
        } else {
            SpringApplication.run(MsUsuariosApplication.class, args);
        }
    }
}
