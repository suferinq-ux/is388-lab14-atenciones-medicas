package pe.edu.unsch.is388.atenciones.dto.atencion;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Datos para crear o reemplazar una atencion medica. */
public record AtencionRequest(
        @NotNull(message = "El paciente es obligatorio")
        Long pacienteId,

        @NotNull(message = "El medico es obligatorio")
        Long medicoId,

        Long especialidadId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDateTime fecha,

        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 300, message = "El motivo no debe superar los 300 caracteres")
        String motivo,

        @Size(max = 1000, message = "El diagnostico no debe superar los 1000 caracteres")
        String diagnostico,

        @Size(max = 1000, message = "Las observaciones no deben superar los 1000 caracteres")
        String observaciones,

        EstadoAtencion estado,

        @PositiveOrZero(message = "El costo no puede ser negativo")
        @DecimalMax(value = "1000000.00", message = "El costo excede el limite permitido")
        BigDecimal costo) {
}
