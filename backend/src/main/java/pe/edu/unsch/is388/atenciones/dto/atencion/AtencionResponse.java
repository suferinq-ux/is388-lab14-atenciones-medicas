package pe.edu.unsch.is388.atenciones.dto.atencion;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

/** Representacion completa de una atencion medica. */
public record AtencionResponse(
        Long id,
        LocalDateTime fecha,
        String motivo,
        String diagnostico,
        String observaciones,
        EstadoAtencion estado,
        BigDecimal costo,
        PacienteResumen paciente,
        MedicoResumen medico,
        EspecialidadResponse especialidad,
        Instant creadoEn,
        Instant actualizadoEn) {
}
