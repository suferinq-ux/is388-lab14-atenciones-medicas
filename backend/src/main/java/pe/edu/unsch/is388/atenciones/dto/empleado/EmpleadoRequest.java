package pe.edu.unsch.is388.atenciones.dto.empleado;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;

import java.time.LocalDate;

/** Datos para registrar un empleado (MEDICO o ADMIN). */
public record EmpleadoRequest(
        @NotNull(message = "La persona es obligatoria")
        Long personaId,

        @NotNull(message = "El rol es obligatorio")
        RolSistema rol,

        @Size(max = 20, message = "El codigo de empleado no debe superar los 20 caracteres")
        String codigoEmpleado,

        @Size(max = 80, message = "El cargo no debe superar los 80 caracteres")
        String cargo,

        @Size(max = 20, message = "El codigo de colegiatura no debe superar los 20 caracteres")
        String codigoColegiatura,

        LocalDate fechaIngreso,

        EstadoRegistro estado) {
}
