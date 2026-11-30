package cl.glowlab.api_gateway.security;

import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class SecurityConfig {
    @Value("${jwt.secret}") private String secret;
    @Bean ReactiveJwtDecoder decoder() {
        return NimbusReactiveJwtDecoder.withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).macAlgorithm(MacAlgorithm.HS256).build();
    }
    @Bean SecurityWebFilterChain security(ServerHttpSecurity http) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> List.of(new SimpleGrantedAuthority("ROLE_" + jwt.getClaimAsString("rol"))));
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable).formLogin(ServerHttpSecurity.FormLoginSpec::disable)
            .authorizeExchange(a -> a
                .pathMatchers(HttpMethod.OPTIONS).permitAll()
                .pathMatchers("/api/v1/*/v3/api-docs", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/webjars/**").permitAll()
                .pathMatchers("/api/v1/usuarios/auth", "/api/v1/catalogo/productos/descontar-stock", "/api/v1/pagos/procesar").denyAll()
                .pathMatchers("/api/v1/auth/**").permitAll()
                .pathMatchers(HttpMethod.POST,"/api/v1/usuarios").permitAll()
                .pathMatchers(HttpMethod.GET,"/api/v1/usuarios/regiones/**","/api/v1/usuarios/comunas/**").permitAll()
                .pathMatchers(HttpMethod.GET,"/api/v1/usuarios/perfil").hasAnyRole("ADMIN","VENDEDOR","CLIENTE")
                .pathMatchers(HttpMethod.PUT,"/api/v1/usuarios/perfil").hasAnyRole("ADMIN","VENDEDOR","CLIENTE")
                .pathMatchers("/api/v1/usuarios/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.GET,"/api/v1/catalogo/productos/criticos").hasAnyRole("ADMIN","VENDEDOR")
                .pathMatchers(HttpMethod.GET,"/api/v1/catalogo/**").permitAll()
                .pathMatchers("/api/v1/catalogo/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.POST,"/api/v1/contenido/mensajes").permitAll()
                .pathMatchers("/api/v1/contenido/mensajes/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.GET,"/api/v1/contenido/articulos/**").permitAll()
                .pathMatchers("/api/v1/contenido/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.POST,"/api/v1/pedidos").hasAnyRole("CLIENTE","ADMIN")
                .pathMatchers(HttpMethod.GET,"/api/v1/pedidos/usuario/**").hasAnyRole("CLIENTE","ADMIN")
                .pathMatchers(HttpMethod.GET,"/api/v1/pedidos/{id}").hasAnyRole("CLIENTE","ADMIN","VENDEDOR")
                .pathMatchers("/api/v1/pedidos/**").hasAnyRole("ADMIN","VENDEDOR")
                .pathMatchers("/api/v1/pagos/**").hasRole("ADMIN")
                .anyExchange().denyAll())
            .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(converter))))
            .build();
    }
}
