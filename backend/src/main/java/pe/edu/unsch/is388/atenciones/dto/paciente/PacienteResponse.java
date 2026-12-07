package pe.edu.unsch.is388.atenciones.dto.paciente;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaResponse;

import java.time.LocalDate;

/** Datos publicos de un paciente. */
public record PacienteResponse(
        Long id,
        PersonaResponse persona,
        String rol,
        String numeroHistoriaClinica,
        String grupoSanguineo,
        String alergias,
        EstadoRegistro estado,
        LocalDate fechaRegistro) {
}
