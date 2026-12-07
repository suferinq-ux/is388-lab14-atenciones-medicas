package pe.edu.unsch.is388.atenciones.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.MedicoEspecialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.dto.empleado.EmpleadoRequest;
import pe.edu.unsch.is388.atenciones.dto.empleado.EmpleadoResponse;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.medico.MedicoResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.is388.atenciones.repository.MedicoEspecialidadRepository;

import java.time.LocalDate;
import java.util.List;

/** Gestion de empleados: administradores y medicos. */
@Service
@Transactional(readOnly = true)
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final MedicoEspecialidadRepository medicoEspecialidadRepository;
    private final PersonaService personaService;
    private final DtoMapper mapper;

    public EmpleadoService(EmpleadoRepository empleadoRepository,
                           MedicoEspecialidadRepository medicoEspecialidadRepository,
                           PersonaService personaService, DtoMapper mapper) {
        this.empleadoRepository = empleadoRepository;
        this.medicoEspecialidadRepository = medicoEspecialidadRepository;
        this.personaService = personaService;
        this.mapper = mapper;
    }

    public List<EmpleadoResponse> listar() {
        return empleadoRepository.findAll().stream().map(mapper::aEmpleado).toList();
    }

    public EmpleadoResponse obtener(Long id) {
        return mapper.aEmpleado(obtenerEntidad(id));
    }

    public Empleado obtenerEntidad(Long id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Empleado", id));
    }

    public Empleado obtenerMedicoActivo(Long id) {
        Empleado empleado = obtenerEntidad(id);
        if (!empleado.esMedico()) {
            throw BusinessException.noProcesable("El empleado indicado no tiene rol MEDICO");
        }
        if (!empleado.estaActivo()) {
            throw BusinessException.noProcesable("El medico se encuentra inactivo");
        }
        return empleado;
    }

    public List<MedicoResponse> listarMedicos() {
        return empleadoRepository.findByRol(RolSistema.MEDICO).stream()
                .map(medico -> new MedicoResponse(
                        medico.getId(),
                        medico.getPersona().getNombre(),
                        medico.getPersona().getEmail(),
                        medico.getCodigoColegiatura(),
                        medico.getCargo(),
                        medico.getEstado(),
                        especialidadesDe(medico.getId())))
                .toList();
    }

    public List<EspecialidadResponse> especialidadesDe(Long medicoId) {
        return medicoEspecialidadRepository.findByMedicoId(medicoId).stream()
                .filter(asignacion -> asignacion.getEstado() == EstadoRegistro.ACTIVO)
                .map(asignacion -> mapper.aEspecialidad(asignacion.getEspecialidad()))
                .toList();
    }

    @Transactional
    public EmpleadoResponse crear(EmpleadoRequest solicitud) {
        validarRol(solicitud);
        if (empleadoRepository.existsByPersonaId(solicitud.personaId())) {
            throw BusinessException.conflicto("La persona indicada ya esta registrada como empleado");
        }
        Persona persona = personaService.obtenerEntidad(solicitud.personaId());

        String codigo = (solicitud.codigoEmpleado() == null || solicitud.codigoEmpleado().isBlank())
                ? generarCodigo()
                : solicitud.codigoEmpleado().trim();
        if (empleadoRepository.existsByCodigoEmpleado(codigo)) {
            throw BusinessException.conflicto("El codigo de empleado ya existe");
        }
        if (solicitud.codigoColegiatura() != null && !solicitud.codigoColegiatura().isBlank()
                && empleadoRepository.existsByCodigoColegiatura(solicitud.codigoColegiatura())) {
            throw BusinessException.conflicto("El codigo de colegiatura ya esta registrado");
        }

        Empleado empleado = new Empleado(persona, solicitud.rol(), codigo);
        empleado.setCargo(solicitud.cargo());
        empleado.setCodigoColegiatura(solicitud.codigoColegiatura());
        empleado.setFechaIngreso(solicitud.fechaIngreso() == null ? LocalDate.now() : solicitud.fechaIngreso());
        empleado.setEstado(solicitud.estado() == null ? EstadoRegistro.ACTIVO : solicitud.estado());
        return mapper.aEmpleado(empleadoRepository.save(empleado));
    }

    @Transactional
    public EmpleadoResponse actualizar(Long id, EmpleadoRequest solicitud) {
        validarRol(solicitud);
        Empleado empleado = obtenerEntidad(id);
        if (!empleado.getPersona().getId().equals(solicitud.personaId())) {
            if (empleadoRepository.existsByPersonaId(solicitud.personaId())) {
                throw BusinessException.conflicto("La persona indicada ya esta registrada como empleado");
            }
            empleado.setPersona(personaService.obtenerEntidad(solicitud.personaId()));
        }
        empleado.setRol(solicitud.rol());
        if (solicitud.codigoEmpleado() != null && !solicitud.codigoEmpleado().isBlank()
                && !solicitud.codigoEmpleado().equals(empleado.getCodigoEmpleado())) {
            if (empleadoRepository.existsByCodigoEmpleado(solicitud.codigoEmpleado())) {
                throw BusinessException.conflicto("El codigo de empleado ya existe");
            }
            empleado.setCodigoEmpleado(solicitud.codigoEmpleado().trim());
        }
        empleado.setCargo(solicitud.cargo());
        empleado.setCodigoColegiatura(solicitud.codigoColegiatura());
        if (solicitud.fechaIngreso() != null) {
            empleado.setFechaIngreso(solicitud.fechaIngreso());
        }
        if (solicitud.estado() != null) {
            empleado.setEstado(solicitud.estado());
        }
        return mapper.aEmpleado(empleadoRepository.save(empleado));
    }

    @Transactional
    public void eliminar(Long id) {
        empleadoRepository.delete(obtenerEntidad(id));
        empleadoRepository.flush();
    }

    private void validarRol(EmpleadoRequest solicitud) {
        if (solicitud.rol() == RolSistema.PACIENTE) {
            throw BusinessException.noProcesable("Un empleado no puede tener rol PACIENTE");
        }
        if (solicitud.rol() == RolSistema.MEDICO
                && (solicitud.codigoColegiatura() == null || solicitud.codigoColegiatura().isBlank())) {
            throw BusinessException.noProcesable("El codigo de colegiatura es obligatorio para un medico");
        }
    }

    private String generarCodigo() {
        long secuencia = empleadoRepository.count() + 1;
        String codigo;
        do {
            codigo = "EMP-%04d".formatted(secuencia++);
        } while (empleadoRepository.existsByCodigoEmpleado(codigo));
        return codigo;
    }

    /** Especialidades activas de un medico, usadas por el modulo de medicos. */
    public List<MedicoEspecialidad> asignacionesDe(Long medicoId) {
        return medicoEspecialidadRepository.findByMedicoId(medicoId);
    }
}
