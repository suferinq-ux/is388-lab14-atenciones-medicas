package pe.edu.unsch.is388.atenciones.dto.medico;

import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;

import java.util.List;

/** Medico con sus especialidades, usado en el endpoint de catalogo. */
public record MedicoResponse(
        Long id,
        String nombre,
        String email,
        String codigoColegiatura,
        String cargo,
        EstadoRegistro estado,
        List<EspecialidadResponse> especialidades) {
}
