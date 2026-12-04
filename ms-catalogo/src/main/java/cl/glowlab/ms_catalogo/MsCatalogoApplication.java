package cl.glowlab.ms_catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@SpringBootApplication
@OpenAPIDefinition(servers = @Server(url = "http://localhost:8080", description = "API Gateway local"))
public class MsCatalogoApplication {
    public static void main(String[] args) { SpringApplication.run(MsCatalogoApplication.class, args); }
}
