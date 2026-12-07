package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    @EntityGraph(attributePaths = "persona")
    Optional<Paciente> findByPersonaId(Long personaId);

    boolean existsByPersonaId(Long personaId);

    boolean existsByNumeroHistoriaClinica(String numeroHistoriaClinica);

    @Override
    @EntityGraph(attributePaths = "persona")
    List<Paciente> findAll();

    @Override
    @EntityGraph(attributePaths = "persona")
    Optional<Paciente> findById(Long id);
}
