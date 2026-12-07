package pe.edu.unsch.is388.atenciones.dto.paciente;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

/** Datos para registrar un paciente a partir de una persona existente. */
public record PacienteRequest(
        @NotNull(message = "La persona es obligatoria")
        Long personaId,

        @Size(max = 20, message = "El numero de historia clinica no debe superar los 20 caracteres")
        String numeroHistoriaClinica,

        @Size(max = 5, message = "El grupo sanguineo no debe superar los 5 caracteres")
        String grupoSanguineo,

        @Size(max = 200, message = "Las alergias no deben superar los 200 caracteres")
        String alergias,

        EstadoRegistro estado) {
}
