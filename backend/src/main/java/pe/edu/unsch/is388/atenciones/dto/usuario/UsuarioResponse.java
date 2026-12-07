package pe.edu.unsch.is388.atenciones.dto.usuario;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

import java.time.Instant;

/** Cuenta de acceso sin datos sensibles. */
public record UsuarioResponse(
        Long id,
        Long personaId,
        String persona,
        String usuario,
        EstadoRegistro estado,
        Instant ultimoAcceso,
        Instant creadoEn) {
}
