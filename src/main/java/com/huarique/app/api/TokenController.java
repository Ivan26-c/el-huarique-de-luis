package com.huarique.app.api;

import com.huarique.app.seguridad.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
public class TokenController {
    private final AuthenticationManager autenticacion;
    private final JwtService jwt;

    public TokenController(AuthenticationManager autenticacion, JwtService jwt) {
        this.autenticacion = autenticacion;
        this.jwt = jwt;
    }

    public record Credenciales(@NotBlank String usuario, @NotBlank String clave) {}

    @PostMapping("/api/auth/token")
    public ResponseEntity<?> emitir(@Valid @RequestBody Credenciales datos) {
        try {
            var cuenta = autenticacion.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(datos.usuario(), datos.clave()));
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                    .body(Map.of("token_type", "Bearer", "access_token", jwt.emitir(cuenta.getName())));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).build();
        }
    }
}
