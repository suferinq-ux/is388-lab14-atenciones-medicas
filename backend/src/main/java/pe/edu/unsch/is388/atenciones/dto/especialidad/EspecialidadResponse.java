package pe.edu.unsch.is388.atenciones.dto.especialidad;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

/** Representacion publica de una especialidad medica. */
public record EspecialidadResponse(
        Long id,
        String nombre,
        String descripcion,
        EstadoRegistro estado) {
}
