package pe.edu.unsch.is388.atenciones.dto.medico;

import jakarta.validation.constraints.NotNull;

/** Cuerpo para asignar una especialidad a un medico. */
public record AsignarEspecialidadRequest(
        @NotNull(message = "La especialidad es obligatoria")
        Long especialidadId) {
}
