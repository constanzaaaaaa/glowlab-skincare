package cl.glowlab.auth_service.controller;

import cl.glowlab.auth_service.dto.*;
import cl.glowlab.auth_service.service.AuthService;
import cl.glowlab.auth_service.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import lombok.RequiredArgsConstructor;
@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service;
    private final JwtUtil jwt;
    @PostMapping("/login") public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO req) { return service.login(req); }
    @PostMapping("/refresh") public LoginResponseDTO refrescar(@Valid @RequestBody TokenRequestDTO req) { return service.refrescar(req.token()); }
    @GetMapping("/validate") public Map<String,Object> validar(@RequestParam String token) {
        try { var c=jwt.validar(token); return Map.of("valido",true,"email",c.getSubject(),"rol",c.getClaimAsString("rol")); }
        catch(io.jsonwebtoken.JwtException | IllegalArgumentException e) { return Map.of("valido",false); }
    }
}
