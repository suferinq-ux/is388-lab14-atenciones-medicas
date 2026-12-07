package pe.edu.unsch.is388.atenciones.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/** Generacion y lectura de tokens JWT firmados con HS256. */
@Service
public class JwtService {

    private final SecretKey clave;
    private final JwtProperties propiedades;

    public JwtService(JwtProperties propiedades) {
        this.propiedades = propiedades;
        byte[] bytes = Decoders.BASE64.decode(propiedades.secret());
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret debe tener al menos 32 bytes (256 bits) codificados en Base64");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
    }

    public String generar(UsuarioPrincipal principal) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(propiedades.issuer())
                .subject(principal.getUsername())
                .claim("uid", principal.getIdUsuario())
                .claim("pid", principal.getIdPersona())
                .claim("pacienteId", principal.getIdPaciente())
                .claim("empleadoId", principal.getIdEmpleado())
                .claim("nombre", principal.getNombre())
                .claim("rol", principal.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(propiedades.expiration())))
                .signWith(clave)
                .compact();
    }

    public Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(propiedades.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Instant expiracion() {
        return Instant.now().plus(propiedades.expiration());
    }

    public long segundosDeVigencia() {
        return propiedades.expiration().toSeconds();
    }
}
