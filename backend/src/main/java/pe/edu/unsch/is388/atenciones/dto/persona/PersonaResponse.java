package pe.edu.unsch.is388.atenciones.dto.persona;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

import java.time.Instant;
import java.time.LocalDate;

/** Representacion publica de una persona. */
public record PersonaResponse(
        Long id,
        String nombre,
        String email,
        String dni,
        String telefono,
        LocalDate fechaNacimiento,
        EstadoRegistro estado,
        Instant creadoEn) {
}
