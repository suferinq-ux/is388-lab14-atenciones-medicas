package pe.edu.unsch.is388.atenciones.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.dto.paciente.PacienteRequest;
import pe.edu.unsch.is388.atenciones.dto.paciente.PacienteResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.PacienteRepository;

import java.time.LocalDate;
import java.util.List;

/** Gestion de pacientes (rol PACIENTE). */
@Service
@Transactional(readOnly = true)
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PersonaService personaService;
    private final DtoMapper mapper;

    public PacienteService(PacienteRepository pacienteRepository, PersonaService personaService,
                           DtoMapper mapper) {
        this.pacienteRepository = pacienteRepository;
        this.personaService = personaService;
        this.mapper = mapper;
    }

    public List<PacienteResponse> listar() {
        return pacienteRepository.findAll().stream().map(mapper::aPaciente).toList();
    }

    public PacienteResponse obtener(Long id) {
        return mapper.aPaciente(obtenerEntidad(id));
    }

    public Paciente obtenerEntidad(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Paciente", id));
    }

    @Transactional
    public PacienteResponse crear(PacienteRequest solicitud) {
        if (pacienteRepository.existsByPersonaId(solicitud.personaId())) {
            throw BusinessException.conflicto("La persona indicada ya esta registrada como paciente");
        }
        Persona persona = personaService.obtenerEntidad(solicitud.personaId());

        String historia = (solicitud.numeroHistoriaClinica() == null
                || solicitud.numeroHistoriaClinica().isBlank())
                ? generarHistoria()
                : solicitud.numeroHistoriaClinica().trim();
        if (pacienteRepository.existsByNumeroHistoriaClinica(historia)) {
            throw BusinessException.conflicto("El numero de historia clinica ya existe");
        }

        Paciente paciente = new Paciente(persona, historia);
        paciente.setRol(RolSistema.PACIENTE);
        paciente.setGrupoSanguineo(solicitud.grupoSanguineo());
        paciente.setAlergias(solicitud.alergias());
        paciente.setEstado(solicitud.estado() == null ? EstadoRegistro.ACTIVO : solicitud.estado());
        paciente.setFechaRegistro(LocalDate.now());
        return mapper.aPaciente(pacienteRepository.save(paciente));
    }

    @Transactional
    public PacienteResponse actualizar(Long id, PacienteRequest solicitud) {
        Paciente paciente = obtenerEntidad(id);
        if (!paciente.getPersona().getId().equals(solicitud.personaId())) {
            if (pacienteRepository.existsByPersonaId(solicitud.personaId())) {
                throw BusinessException.conflicto("La persona indicada ya esta registrada como paciente");
            }
            paciente.setPersona(personaService.obtenerEntidad(solicitud.personaId()));
        }
        if (solicitud.numeroHistoriaClinica() != null && !solicitud.numeroHistoriaClinica().isBlank()
                && !solicitud.numeroHistoriaClinica().equals(paciente.getNumeroHistoriaClinica())) {
            if (pacienteRepository.existsByNumeroHistoriaClinica(solicitud.numeroHistoriaClinica())) {
                throw BusinessException.conflicto("El numero de historia clinica ya existe");
            }
            paciente.setNumeroHistoriaClinica(solicitud.numeroHistoriaClinica().trim());
        }
        paciente.setGrupoSanguineo(solicitud.grupoSanguineo());
        paciente.setAlergias(solicitud.alergias());
        if (solicitud.estado() != null) {
            paciente.setEstado(solicitud.estado());
        }
        return mapper.aPaciente(pacienteRepository.save(paciente));
    }

    @Transactional
    public void eliminar(Long id) {
        pacienteRepository.delete(obtenerEntidad(id));
        pacienteRepository.flush();
    }

    private String generarHistoria() {
        long secuencia = pacienteRepository.count() + 1;
        String historia;
        do {
            historia = "HC-%d-%04d".formatted(LocalDate.now().getYear(), secuencia++);
        } while (pacienteRepository.existsByNumeroHistoriaClinica(historia));
        return historia;
    }
}
