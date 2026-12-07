package pe.edu.unsch.is388.atenciones.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuracion del token JWT tomada de application.yml.
 *
 * @param secret     clave HMAC codificada en Base64 (minimo 32 bytes)
 * @param expiration vigencia del token
 * @param issuer     emisor que se valida al parsear el token
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration expiration, String issuer) {
}
