package pe.edu.unsch.is388.atenciones.dto.especialidad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

/** Datos de entrada del catalogo de especialidades. */
public record EspecialidadRequest(
        @NotBlank(message = "El nombre de la especialidad es obligatorio")
        @Size(max = 100, message = "El nombre no debe superar los 100 caracteres")
        String nombre,

        @Size(max = 250, message = "La descripcion no debe superar los 250 caracteres")
        String descripcion,

        EstadoRegistro estado) {
}
