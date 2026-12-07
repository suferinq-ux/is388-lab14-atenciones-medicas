package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unsch.is388.atenciones.domain.entity.Atencion;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;
import pe.edu.unsch.is388.atenciones.repository.projection.AtencionPorEspecialidadView;
import pe.edu.unsch.is388.atenciones.repository.projection.AtencionPorMedicoView;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    /**
     * Consulta personalizada principal: filtra de forma opcional por medico,
     * paciente, estado y rango de fechas, con paginacion en base de datos.
     */
    @EntityGraph(attributePaths = {"paciente.persona", "medico.persona", "especialidad"})
    @Query("""
            SELECT a FROM Atencion a
            WHERE (:medicoId IS NULL OR a.medico.id = :medicoId)
              AND (:pacienteId IS NULL OR a.paciente.id = :pacienteId)
              AND (:estado IS NULL OR a.estado = :estado)
              AND (:desde IS NULL OR a.fecha >= :desde)
              AND (:hasta IS NULL OR a.fecha <= :hasta)
            """)
    Page<Atencion> buscar(
            @Param("medicoId") Long medicoId,
            @Param("pacienteId") Long pacienteId,
            @Param("estado") EstadoAtencion estado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);

    /** Consulta personalizada por dia exacto y medico (fecha/hora de inicio y fin). */
    @EntityGraph(attributePaths = {"paciente.persona", "medico.persona", "especialidad"})
    @Query("""
            SELECT a FROM Atencion a
            WHERE a.fecha BETWEEN :desde AND :hasta
              AND (:medicoId IS NULL OR a.medico.id = :medicoId)
            ORDER BY a.fecha ASC
            """)
    List<Atencion> buscarPorFechaYMedico(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("medicoId") Long medicoId);

    @EntityGraph(attributePaths = {"paciente.persona", "medico.persona", "especialidad"})
    Page<Atencion> findByPacienteId(Long pacienteId, Pageable pageable);

    @EntityGraph(attributePaths = {"paciente.persona", "medico.persona", "especialidad"})
    Page<Atencion> findByMedicoId(Long medicoId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"paciente.persona", "medico.persona", "especialidad"})
    Optional<Atencion> findById(Long id);

    boolean existsByPacienteIdAndMedicoIdAndFecha(Long pacienteId, Long medicoId, LocalDateTime fecha);

    boolean existsByPacienteIdAndMedicoIdAndFechaAndIdNot(Long pacienteId, Long medicoId,
                                                          LocalDateTime fecha, Long id);

    long countByEstado(EstadoAtencion estado);

    /** Reporte agrupado por especialidad (proyeccion de interfaz). */
    @Query("""
            SELECT e.nombre AS especialidad, COUNT(a) AS total, SUM(a.costo) AS monto
            FROM Atencion a
            JOIN a.especialidad e
            GROUP BY e.id, e.nombre
            ORDER BY COUNT(a) DESC
            """)
    List<AtencionPorEspecialidadView> estadisticasPorEspecialidad();

    /** Ranking de atenciones por medico. */
    @Query("""
            SELECT m.id AS medicoId, p.nombre AS medico, COUNT(a) AS total
            FROM Atencion a
            JOIN a.medico m
            JOIN m.persona p
            GROUP BY m.id, p.nombre
            ORDER BY COUNT(a) DESC
            """)
    List<AtencionPorMedicoView> rankingPorMedico();

    /** Suma de costos de atenciones no canceladas de un paciente. */
    @Query("""
            SELECT COALESCE(SUM(a.costo), 0) FROM Atencion a
            WHERE a.paciente.id = :pacienteId AND a.estado <> pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion.CANCELADA
            """)
    BigDecimal totalFacturadoPaciente(@Param("pacienteId") Long pacienteId);
}
