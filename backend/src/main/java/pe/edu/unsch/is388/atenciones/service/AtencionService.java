package pe.edu.unsch.is388.atenciones.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Atencion;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.dto.atencion.AtencionRequest;
import pe.edu.unsch.is388.atenciones.dto.atencion.AtencionResponse;
import pe.edu.unsch.is388.atenciones.dto.atencion.EstadisticaEspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.atencion.RankingMedicoResponse;
import pe.edu.unsch.is388.atenciones.dto.common.PageResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.AtencionRepository;
import pe.edu.unsch.is388.atenciones.security.SecurityUtils;
import pe.edu.unsch.is388.atenciones.security.UsuarioPrincipal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Logica de negocio de las atenciones medicas. Concentra las validaciones de
 * referencias, las reglas de propiedad por rol y la paginacion.
 */
@Service
@Transactional(readOnly = true)
public class AtencionService {

    private static final Set<String> CAMPOS_ORDENABLES =
            Set.of("fecha", "estado", "costo", "id", "creadoEn");

    private final AtencionRepository atencionRepository;
    private final PacienteService pacienteService;
    private final EmpleadoService empleadoService;
    private final EspecialidadService especialidadService;
    private final MedicoService medicoService;
    private final DtoMapper mapper;

    public AtencionService(AtencionRepository atencionRepository,
                           PacienteService pacienteService,
                           EmpleadoService empleadoService,
                           EspecialidadService especialidadService,
                           MedicoService medicoService,
                           DtoMapper mapper) {
        this.atencionRepository = atencionRepository;
        this.pacienteService = pacienteService;
        this.empleadoService = empleadoService;
        this.especialidadService = especialidadService;
        this.medicoService = medicoService;
        this.mapper = mapper;
    }

    /** Listado global paginado con filtros opcionales (solo ADMIN). */
    public PageResponse<AtencionResponse> listar(Long medicoId, Long pacienteId, EstadoAtencion estado,
                                                 LocalDate desde, LocalDate hasta,
                                                 int pagina, int tamano, String orden) {
        Page<Atencion> resultado = atencionRepository.buscar(
                medicoId, pacienteId, estado,
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.atTime(23, 59, 59),
                construirPageable(pagina, tamano, orden));
        return PageResponse.desde(resultado.map(mapper::aAtencion));
    }

    /** Atenciones del paciente autenticado (rol PACIENTE). */
    public PageResponse<AtencionResponse> misAtenciones(int pagina, int tamano) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        if (principal.getIdPaciente() == null) {
            throw new AccessDeniedException("El usuario autenticado no tiene perfil de paciente");
        }
        Pageable pageable = construirPageable(pagina, tamano, null);
        return PageResponse.desde(
                atencionRepository.findByPacienteId(principal.getIdPaciente(), pageable)
                        .map(mapper::aAtencion));
    }

    /** Detalle con control de propiedad: un paciente solo ve sus atenciones. */
    public AtencionResponse obtener(Long id) {
        Atencion atencion = buscar(id);
        verificarPuedeVer(atencion);
        return mapper.aAtencion(atencion);
    }

    @Transactional
    public AtencionResponse crear(AtencionRequest solicitud) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        if (principal.getRol() == RolSistema.MEDICO
                && !solicitud.medicoId().equals(principal.getIdEmpleado())) {
            throw new AccessDeniedException("Un medico solo puede registrar atenciones propias");
        }

        Paciente paciente = pacienteService.obtenerEntidad(solicitud.pacienteId());
        if (!paciente.estaActivo()) {
            throw BusinessException.noProcesable("El paciente se encuentra inactivo");
        }
        Empleado medico = empleadoService.obtenerMedicoActivo(solicitud.medicoId());
        Especialidad especialidad = resolverEspecialidad(solicitud.especialidadId(), medico);

        if (atencionRepository.existsByPacienteIdAndMedicoIdAndFecha(
                paciente.getId(), medico.getId(), solicitud.fecha())) {
            throw BusinessException.conflicto(
                    "Ya existe una atencion para ese paciente con el mismo medico y fecha/hora");
        }

        Atencion atencion = new Atencion();
        aplicar(atencion, solicitud, paciente, medico, especialidad);
        atencion.setEstado(solicitud.estado() == null ? EstadoAtencion.REGISTRADA : solicitud.estado());
        return mapper.aAtencion(atencionRepository.save(atencion));
    }

    @Transactional
    public AtencionResponse actualizar(Long id, AtencionRequest solicitud) {
        Atencion atencion = buscar(id);
        UsuarioPrincipal principal = SecurityUtils.actual();
        verificarPuedeModificar(atencion, principal, solicitud);

        Paciente paciente = pacienteService.obtenerEntidad(solicitud.pacienteId());
        if (!paciente.estaActivo()) {
            throw BusinessException.noProcesable("El paciente se encuentra inactivo");
        }
        Empleado medico = empleadoService.obtenerMedicoActivo(solicitud.medicoId());
        Especialidad especialidad = resolverEspecialidad(solicitud.especialidadId(), medico);

        if (atencionRepository.existsByPacienteIdAndMedicoIdAndFechaAndIdNot(
                paciente.getId(), medico.getId(), solicitud.fecha(), id)) {
            throw BusinessException.conflicto(
                    "Ya existe otra atencion para ese paciente con el mismo medico y fecha/hora");
        }

        aplicar(atencion, solicitud, paciente, medico, especialidad);
        if (solicitud.estado() != null) {
            atencion.setEstado(solicitud.estado());
        }
        return mapper.aAtencion(atencionRepository.save(atencion));
    }

    @Transactional
    public AtencionResponse cambiarEstado(Long id, EstadoAtencion nuevoEstado) {
        Atencion atencion = buscar(id);
        verificarPuedeModificar(atencion, SecurityUtils.actual(), null);
        atencion.setEstado(nuevoEstado);
        return mapper.aAtencion(atencionRepository.save(atencion));
    }

    @Transactional
    public void eliminar(Long id) {
        atencionRepository.delete(buscar(id));
        atencionRepository.flush();
    }

    /** Consulta personalizada por fecha exacta y, opcionalmente, medico. */
    public List<AtencionResponse> buscarPorFecha(LocalDate fecha, Long medicoId) {
        if (fecha == null) {
            throw BusinessException.noProcesable("El parametro fecha es obligatorio (formato yyyy-MM-dd)");
        }
        Long filtroMedico = medicoId;
        UsuarioPrincipal principal = SecurityUtils.actual();
        if (principal.getRol() == RolSistema.MEDICO) {
            filtroMedico = principal.getIdEmpleado();
        }
        return atencionRepository.buscarPorFechaYMedico(
                        fecha.atStartOfDay(), fecha.atTime(23, 59, 59), filtroMedico)
                .stream()
                .map(mapper::aAtencion)
                .toList();
    }

    /** Reporte agrupado por especialidad usando @Query con proyeccion. */
    public List<EstadisticaEspecialidadResponse> estadisticasPorEspecialidad() {
        return atencionRepository.estadisticasPorEspecialidad().stream()
                .map(fila -> new EstadisticaEspecialidadResponse(
                        fila.getEspecialidad(), fila.getTotal(), fila.getMonto()))
                .toList();
    }

    public List<RankingMedicoResponse> rankingPorMedico() {
        return atencionRepository.rankingPorMedico().stream()
                .map(fila -> new RankingMedicoResponse(
                        fila.getMedicoId(), fila.getMedico(), fila.getTotal()))
                .toList();
    }

    public BigDecimal totalFacturadoPaciente(Long pacienteId) {
        pacienteService.obtenerEntidad(pacienteId);
        return atencionRepository.totalFacturadoPaciente(pacienteId);
    }

    private Atencion buscar(Long id) {
        return atencionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Atencion", id));
    }

    private void verificarPuedeVer(Atencion atencion) {
        UsuarioPrincipal principal = SecurityUtils.actual();
        if (principal.getRol() == RolSistema.PACIENTE
                && !atencion.getPaciente().getId().equals(principal.getIdPaciente())) {
            throw new AccessDeniedException("El paciente solo puede consultar sus propias atenciones");
        }
        if (principal.getRol() == RolSistema.MEDICO
                && !atencion.getMedico().getId().equals(principal.getIdEmpleado())) {
            throw new AccessDeniedException("El medico solo puede consultar sus propias atenciones");
        }
    }

    private void verificarPuedeModificar(Atencion atencion, UsuarioPrincipal principal,
                                         AtencionRequest solicitud) {
        if (principal.getRol() == RolSistema.ADMIN) {
            return;
        }
        if (principal.getRol() != RolSistema.MEDICO
                || !atencion.getMedico().getId().equals(principal.getIdEmpleado())) {
            throw new AccessDeniedException("No tiene permiso para modificar esta atencion");
        }
        if (solicitud != null && (!solicitud.medicoId().equals(principal.getIdEmpleado())
                || !solicitud.pacienteId().equals(atencion.getPaciente().getId()))) {
            throw new AccessDeniedException(
                    "Un medico no puede reasignar la atencion a otro medico ni cambiar de paciente");
        }
    }

    private Especialidad resolverEspecialidad(Long especialidadId, Empleado medico) {
        if (especialidadId == null) {
            return null;
        }
        Especialidad especialidad = especialidadService.obtenerEntidad(especialidadId);
        if (!medicoService.medicoTieneEspecialidad(medico.getId(), especialidadId)) {
            throw BusinessException.noProcesable(
                    "La especialidad indicada no esta asignada al medico seleccionado");
        }
        return especialidad;
    }

    private void aplicar(Atencion atencion, AtencionRequest solicitud, Paciente paciente,
                         Empleado medico, Especialidad especialidad) {
        atencion.setFecha(solicitud.fecha());
        atencion.setMotivo(solicitud.motivo().trim());
        atencion.setDiagnostico(solicitud.diagnostico());
        atencion.setObservaciones(solicitud.observaciones());
        atencion.setCosto(solicitud.costo());
        atencion.setPaciente(paciente);
        atencion.setMedico(medico);
        atencion.setEspecialidad(especialidad);
    }

    private Pageable construirPageable(int pagina, int tamano, String orden) {
        int numeroPagina = Math.max(pagina, 0);
        int tamanoPagina = Math.min(Math.max(tamano, 1), 100);

        Sort sort = Sort.by(Sort.Direction.DESC, "fecha");
        if (orden != null && !orden.isBlank()) {
            String[] partes = orden.split(",");
            String campo = partes[0].trim();
            if (!CAMPOS_ORDENABLES.contains(campo)) {
                throw BusinessException.noProcesable(
                        "Orden no permitido. Campos validos: " + CAMPOS_ORDENABLES);
            }
            Sort.Direction direccion = (partes.length > 1 && partes[1].trim().equalsIgnoreCase("asc"))
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            sort = Sort.by(direccion, campo);
        }
        return PageRequest.of(numeroPagina, tamanoPagina, sort);
    }
}
