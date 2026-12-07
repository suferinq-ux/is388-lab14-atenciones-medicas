package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;

import java.util.List;

public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Especialidad> findByEstadoOrderByNombreAsc(pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro estado);
}
