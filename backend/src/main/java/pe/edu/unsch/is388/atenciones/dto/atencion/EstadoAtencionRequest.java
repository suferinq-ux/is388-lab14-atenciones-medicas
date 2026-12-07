package pe.edu.unsch.is388.atenciones.dto.atencion;

import jakarta.validation.constraints.NotNull;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;

/** Cambio de estado de una atencion (PATCH). */
public record EstadoAtencionRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoAtencion estado) {
}
