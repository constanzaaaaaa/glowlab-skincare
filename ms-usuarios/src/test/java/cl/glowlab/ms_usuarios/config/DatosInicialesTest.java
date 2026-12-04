package cl.glowlab.ms_usuarios.config;

import cl.glowlab.ms_usuarios.model.Usuario;
import cl.glowlab.ms_usuarios.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatosInicialesTest {
    @Test void respetaLongitudDelFrontend() {
        assertTrue(DatosIniciales.claveDemoValida("1234"));
        assertTrue(DatosIniciales.claveDemoValida("Abcd123456"));
        assertFalse(DatosIniciales.claveDemoValida("123"));
        assertFalse(DatosIniciales.claveDemoValida("Abcd1234567"));
        assertFalse(DatosIniciales.claveDemoValida("    "));
        assertFalse(DatosIniciales.claveDemoValida(null));
    }

    @Test void restableceCuentasExistentesConBCryptSinCambiarRolesNiEstado() {
        RegionRepository regiones = mock(RegionRepository.class);
        ComunaRepository comunas = mock(ComunaRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        when(regiones.count()).thenReturn(3L);
        when(usuarios.count()).thenReturn(4L);
        Usuario admin = cuenta(usuarios, "admin@gmail.com", "123456785", Usuario.Rol.ADMIN);
        Usuario vendedor = cuenta(usuarios, "vendedor@gmail.com", "987654325", Usuario.Rol.VENDEDOR);
        Usuario camila = cuenta(usuarios, "camila@gmail.com", "112223339", Usuario.Rol.CLIENTE);
        Usuario diego = cuenta(usuarios, "diego@duoc.cl", "201113334", Usuario.Rol.CLIENTE);
        camila.setEstado(Usuario.Estado.INACTIVO);
        DatosIniciales iniciales = new DatosIniciales(regiones, comunas, usuarios, encoder);
        ReflectionTestUtils.setField(iniciales, "demoPassword", "Ejemplo8");
        iniciales.run();
        verify(usuarios, never()).save(any());
        iniciales.run(DatosIniciales.RESET_DEMO_ARG);
        for (Usuario u : new Usuario[]{admin, vendedor, camila, diego}) {
            assertTrue(encoder.matches("Ejemplo8", u.getPassword()));
            verify(usuarios).save(u);
        }
        assertEquals(Usuario.Rol.ADMIN, admin.getRol());
        assertEquals(Usuario.Rol.VENDEDOR, vendedor.getRol());
        assertEquals(Usuario.Estado.INACTIVO, camila.getEstado());
    }

    private Usuario cuenta(UsuarioRepository repo, String email, String run, Usuario.Rol rol) {
        Usuario u = new Usuario();
        u.setEmail(email); u.setRun(run); u.setRol(rol); u.setPassword("hash anterior");
        when(repo.findByEmailIgnoreCase(email)).thenReturn(Optional.of(u));
        return u;
    }
}
