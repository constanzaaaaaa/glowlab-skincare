package cl.glowlab.auth_service.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import cl.glowlab.auth_service.dto.UsuarioDTO;
@Component
public class JwtUtil {
    private final SecretKey key;
    public JwtUtil(@Value("${jwt.secret}") String secret) { key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
    public String generar(UsuarioDTO u) {
        Instant ahora=Instant.now();
        return Jwts.builder().subject(u.email()).claim("id",u.id()).claim("rol",u.rol()).issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plusSeconds(3600))).signWith(key,Jwts.SIG.HS256).compact();
    }
    public Claims validar(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
