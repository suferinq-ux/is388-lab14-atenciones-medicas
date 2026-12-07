package pe.edu.unsch.is388.atenciones.dto.atencion;

import java.math.BigDecimal;

/** Fila del reporte de atenciones por especialidad. */
public record EstadisticaEspecialidadResponse(
        String especialidad,
        Long total,
        BigDecimal monto) {
}
