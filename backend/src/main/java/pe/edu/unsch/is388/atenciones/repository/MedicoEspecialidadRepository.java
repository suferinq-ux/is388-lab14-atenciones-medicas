package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.is388.atenciones.domain.entity.MedicoEspecialidad;

import java.util.List;
import java.util.Optional;

public interface MedicoEspecialidadRepository extends JpaRepository<MedicoEspecialidad, Long> {

    @EntityGraph(attributePaths = "especialidad")
    List<MedicoEspecialidad> findByMedicoId(Long medicoId);

    @EntityGraph(attributePaths = "especialidad")
    List<MedicoEspecialidad> findByMedicoIdAndEstado(Long medicoId,
            pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro estado);

    Optional<MedicoEspecialidad> findByMedicoIdAndEspecialidadId(Long medicoId, Long especialidadId);

    boolean existsByMedicoIdAndEspecialidadId(Long medicoId, Long especialidadId);

    boolean existsByEspecialidadId(Long especialidadId);
}
