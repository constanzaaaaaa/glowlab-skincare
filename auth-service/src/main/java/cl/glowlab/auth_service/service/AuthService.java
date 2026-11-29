package cl.glowlab.auth_service.service;

import cl.glowlab.auth_service.client.UsuarioClient;
import cl.glowlab.auth_service.dto.*;
import cl.glowlab.auth_service.util.JwtUtil;
import feign.FeignException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor
public class AuthService {
    private final UsuarioClient usuarios;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    public LoginResponseDTO login(LoginRequestDTO req) {
        UsuarioDTO u;
        try { u=usuarios.buscar(req.email()); } catch(FeignException.NotFound e) { throw rechazo(); }
        if(!"ACTIVO".equals(u.estado()) || !encoder.matches(req.password(),u.password())) throw rechazo();
        return respuesta(u);
    }
    public LoginResponseDTO refrescar(String token) {
        try {
            var claims=jwt.refrescable(token);
            UsuarioDTO u=usuarios.buscar(claims.getSubject());
            if(!"ACTIVO".equals(u.estado()) || !String.valueOf(u.id()).equals(String.valueOf(claims.get("id")))) throw rechazo();
            return respuesta(u);
        } catch(io.jsonwebtoken.JwtException | IllegalArgumentException | FeignException.NotFound e) { throw rechazo(); }
    }
    private LoginResponseDTO respuesta(UsuarioDTO u) { return new LoginResponseDTO(jwt.generar(u),"Bearer",new LoginResponseDTO.UsuarioPublico(u.id(),u.run(),u.nombre(),u.apellidos(),u.email(),u.rol(),u.estado())); }
    private ResponseStatusException rechazo() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas"); }
}
