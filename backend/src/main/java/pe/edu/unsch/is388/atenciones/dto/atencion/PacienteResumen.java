package pe.edu.unsch.is388.atenciones.dto.atencion;

/** Datos minimos del paciente embebidos en una atencion. */
public record PacienteResumen(
        Long id,
        String nombre,
        String email,
        String numeroHistoriaClinica) {
}
