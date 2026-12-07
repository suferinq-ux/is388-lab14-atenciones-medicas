package pe.edu.unsch.is388.atenciones.dto.auth;

import java.time.Instant;

/** Respuesta del login: token JWT y datos minimos del usuario autenticado. */
public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        Instant expiraEn,
        UsuarioAutenticadoResponse usuario) {
}
