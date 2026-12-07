package pe.edu.unsch.is388.atenciones.dto.empleado;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaResponse;

import java.time.LocalDate;

/** Datos publicos de un empleado. */
public record EmpleadoResponse(
        Long id,
        PersonaResponse persona,
        RolSistema rol,
        String codigoEmpleado,
        String cargo,
        String codigoColegiatura,
        LocalDate fechaIngreso,
        EstadoRegistro estado) {
}
