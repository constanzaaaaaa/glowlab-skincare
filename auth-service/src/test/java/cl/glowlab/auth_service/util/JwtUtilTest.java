package cl.glowlab.auth_service.util;

import cl.glowlab.auth_service.dto.UsuarioDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    @Test void firmaYRecuperaRol() {
        JwtUtil jwt=new JwtUtil("clave-solo-para-prueba-unitaria-1234567890");
        UsuarioDTO u=new UsuarioDTO(1L,"123456785","Admin","Glowlab","admin@gmail.com","hash","ADMIN","ACTIVO");
        var claims=jwt.validar(jwt.generar(u));
        assertEquals("admin@gmail.com",claims.getSubject());
        assertEquals("ADMIN",claims.get("rol",String.class));
        assertEquals("1",String.valueOf(claims.get("id")));
    }
    @Test void rechazaClaveCorta() {
        assertThrows(IllegalArgumentException.class,()->new JwtUtil("corta"));
    }
}
