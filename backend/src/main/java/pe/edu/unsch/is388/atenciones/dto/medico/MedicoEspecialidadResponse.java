package pe.edu.unsch.is388.atenciones.dto.medico;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

import java.time.LocalDate;

/** Vinculo entre un medico y una especialidad. */
public record MedicoEspecialidadResponse(
        Long id,
        Long medicoId,
        String medico,
        Long especialidadId,
        String especialidad,
        EstadoRegistro estado,
        LocalDate fechaAsignacion) {
}
