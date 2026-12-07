package pe.edu.unsch.is388.atenciones.dto.atencion;

/** Datos minimos del medico embebidos en una atencion. */
public record MedicoResumen(
        Long id,
        String nombre,
        String email,
        String codigoColegiatura) {
}
