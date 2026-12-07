package pe.edu.unsch.is388.atenciones.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadRequest;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.EspecialidadRepository;

import java.util.List;

/** CRUD del catalogo de especialidades medicas. */
@Service
@Transactional(readOnly = true)
public class EspecialidadService {

    private final EspecialidadRepository especialidadRepository;
    private final DtoMapper mapper;

    public EspecialidadService(EspecialidadRepository especialidadRepository, DtoMapper mapper) {
        this.especialidadRepository = especialidadRepository;
        this.mapper = mapper;
    }

    public List<EspecialidadResponse> listar(boolean soloActivas) {
        List<Especialidad> resultado = soloActivas
                ? especialidadRepository.findByEstadoOrderByNombreAsc(EstadoRegistro.ACTIVO)
                : especialidadRepository.findAll();
        return resultado.stream().map(mapper::aEspecialidad).toList();
    }

    public EspecialidadResponse obtener(Long id) {
        return mapper.aEspecialidad(obtenerEntidad(id));
    }

    public Especialidad obtenerEntidad(Long id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Especialidad", id));
    }

    @Transactional
    public EspecialidadResponse crear(EspecialidadRequest solicitud) {
        if (especialidadRepository.existsByNombreIgnoreCase(solicitud.nombre())) {
            throw BusinessException.conflicto("La especialidad ya existe");
        }
        Especialidad especialidad = new Especialidad(solicitud.nombre().trim(),
                solicitud.descripcion());
        especialidad.setEstado(solicitud.estado() == null ? EstadoRegistro.ACTIVO : solicitud.estado());
        return mapper.aEspecialidad(especialidadRepository.save(especialidad));
    }

    @Transactional
    public EspecialidadResponse actualizar(Long id, EspecialidadRequest solicitud) {
        Especialidad especialidad = obtenerEntidad(id);
        if (!especialidad.getNombre().equalsIgnoreCase(solicitud.nombre())
                && especialidadRepository.existsByNombreIgnoreCase(solicitud.nombre())) {
            throw BusinessException.conflicto("Ya existe otra especialidad con ese nombre");
        }
        especialidad.setNombre(solicitud.nombre().trim());
        especialidad.setDescripcion(solicitud.descripcion());
        if (solicitud.estado() != null) {
            especialidad.setEstado(solicitud.estado());
        }
        return mapper.aEspecialidad(especialidadRepository.save(especialidad));
    }

    @Transactional
    public void eliminar(Long id) {
        especialidadRepository.delete(obtenerEntidad(id));
        especialidadRepository.flush();
    }
}
