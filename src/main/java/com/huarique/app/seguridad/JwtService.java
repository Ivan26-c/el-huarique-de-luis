package com.huarique.app.seguridad;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey clave;
    private final long minutos;

    public JwtService(@Value("${app.jwt.clave}") String claveBase64, @Value("${app.jwt.minutos}") long minutos) {
        clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(claveBase64));
        this.minutos = minutos;
    }

    public String emitir(String usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder().issuer("el-huarique").subject(usuario)
                .issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plus(minutos, ChronoUnit.MINUTES)))
                .signWith(clave).compact();
    }

    public String verificar(String token) {
        return Jwts.parser().verifyWith(clave).requireIssuer("el-huarique").build()
                .parseSignedClaims(token).getPayload().getSubject();
    }
}
