package pe.edu.unsch.is388.atenciones.repository.projection;

import java.math.BigDecimal;

/**
 * Proyeccion de solo lectura para el reporte de atenciones agrupadas por
 * especialidad (consulta JPQL personalizada con constructor de alias).
 */
public interface AtencionPorEspecialidadView {

    String getEspecialidad();

    Long getTotal();

    BigDecimal getMonto();
}
