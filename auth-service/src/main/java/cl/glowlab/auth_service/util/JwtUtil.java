package cl.glowlab.auth_service.util;

import io.jsonwebtoken.*;
import javax.crypto.spec.SecretKeySpec;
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
    public JwtUtil(@Value("${jwt.secret}") String secret) { byte[] bytes=secret.getBytes(StandardCharsets.UTF_8); if(bytes.length<32) throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes"); key=new SecretKeySpec(bytes,"HmacSHA256"); }
    public String generar(UsuarioDTO u) {
        Instant ahora=Instant.now();
        return Jwts.builder().subject(u.email()).claim("id",u.id()).claim("rol",u.rol()).issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plusSeconds(3600))).signWith(key,Jwts.SIG.HS256).compact();
    }
    public Claims refrescable(String token) {
        try { return validar(token); }
        catch(ExpiredJwtException e) {
            Claims c=e.getClaims();
            if(c.getExpiration().toInstant().plusSeconds(7L*24*3600).isBefore(Instant.now())) throw e;
            return c;
        }
    }
    public Claims validar(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
