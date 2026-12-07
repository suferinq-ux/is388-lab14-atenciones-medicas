package pe.edu.unsch.is388.atenciones.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.MedicoEspecialidad;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.medico.MedicoEspecialidadResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.MedicoEspecialidadRepository;

import java.time.LocalDate;
import java.util.List;

/** Asignacion y retiro de especialidades de un medico (relacion N:M). */
@Service
@Transactional(readOnly = true)
public class MedicoService {

    private final MedicoEspecialidadRepository medicoEspecialidadRepository;
    private final EmpleadoService empleadoService;
    private final EspecialidadService especialidadService;
    private final DtoMapper mapper;

    public MedicoService(MedicoEspecialidadRepository medicoEspecialidadRepository,
                         EmpleadoService empleadoService,
                         EspecialidadService especialidadService,
                         DtoMapper mapper) {
        this.medicoEspecialidadRepository = medicoEspecialidadRepository;
        this.empleadoService = empleadoService;
        this.especialidadService = especialidadService;
        this.mapper = mapper;
    }

    public List<MedicoEspecialidadResponse> listarEspecialidades(Long medicoId) {
        empleadoService.obtenerMedicoActivo(medicoId);
        return medicoEspecialidadRepository.findByMedicoId(medicoId).stream()
                .map(mapper::aMedicoEspecialidad)
                .toList();
    }

    @Transactional
    public MedicoEspecialidadResponse asignar(Long medicoId, Long especialidadId) {
        Empleado medico = empleadoService.obtenerMedicoActivo(medicoId);
        Especialidad especialidad = especialidadService.obtenerEntidad(especialidadId);

        return medicoEspecialidadRepository
                .findByMedicoIdAndEspecialidadId(medicoId, especialidadId)
                .map(existente -> {
                    if (existente.getEstado() == EstadoRegistro.ACTIVO) {
                        throw BusinessException.conflicto("La especialidad ya esta asignada al medico");
                    }
                    existente.setEstado(EstadoRegistro.ACTIVO);
                    existente.setFechaAsignacion(LocalDate.now());
                    return mapper.aMedicoEspecialidad(medicoEspecialidadRepository.save(existente));
                })
                .orElseGet(() -> {
                    MedicoEspecialidad asignacion = new MedicoEspecialidad(medico, especialidad);
                    asignacion.setEstado(EstadoRegistro.ACTIVO);
                    asignacion.setFechaAsignacion(LocalDate.now());
                    return mapper.aMedicoEspecialidad(medicoEspecialidadRepository.save(asignacion));
                });
    }

    @Transactional
    public void retirar(Long medicoId, Long especialidadId) {
        MedicoEspecialidad asignacion = medicoEspecialidadRepository
                .findByMedicoIdAndEspecialidadId(medicoId, especialidadId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El medico no tiene asignada la especialidad indicada"));
        medicoEspecialidadRepository.delete(asignacion);
        medicoEspecialidadRepository.flush();
    }

    public boolean medicoTieneEspecialidad(Long medicoId, Long especialidadId) {
        return medicoEspecialidadRepository.existsByMedicoIdAndEspecialidadId(medicoId, especialidadId);
    }
}
