package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    @EntityGraph(attributePaths = "persona")
    Optional<Empleado> findByPersonaId(Long personaId);

    boolean existsByPersonaId(Long personaId);

    boolean existsByCodigoEmpleado(String codigoEmpleado);

    boolean existsByCodigoColegiatura(String codigoColegiatura);

    @EntityGraph(attributePaths = "persona")
    List<Empleado> findByRol(RolSistema rol);

    @Override
    @EntityGraph(attributePaths = "persona")
    List<Empleado> findAll();

    @Override
    @EntityGraph(attributePaths = "persona")
    Optional<Empleado> findById(Long id);
}
