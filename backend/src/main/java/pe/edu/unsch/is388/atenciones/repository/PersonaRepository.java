package pe.edu.unsch.is388.atenciones.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDni(String dni);

    Optional<Persona> findByEmailIgnoreCase(String email);

    Page<Persona> findByEstado(EstadoRegistro estado, Pageable pageable);

    @Query("SELECT p FROM Persona p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))")
    Page<Persona> buscarPorNombre(@Param("texto") String texto, Pageable pageable);
}
