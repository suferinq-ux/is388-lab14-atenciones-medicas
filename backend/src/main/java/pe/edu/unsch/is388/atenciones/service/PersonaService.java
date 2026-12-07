package pe.edu.unsch.is388.atenciones.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.common.PageResponse;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaRequest;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaResponse;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.PersonaRepository;

import java.util.List;

/** CRUD de personas y reglas de unicidad del correo electronico. */
@Service
@Transactional(readOnly = true)
public class PersonaService {

    private final PersonaRepository personaRepository;
    private final DtoMapper mapper;

    public PersonaService(PersonaRepository personaRepository, DtoMapper mapper) {
        this.personaRepository = personaRepository;
        this.mapper = mapper;
    }

    public List<PersonaResponse> listar() {
        return personaRepository.findAll(Sort.by("id")).stream()
                .map(mapper::aPersona)
                .toList();
    }

    public PageResponse<PersonaResponse> listarPaginado(int pagina, int tamano, String texto) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamano, 1), 100),
                Sort.by("id").ascending());
        Page<Persona> resultado = (texto == null || texto.isBlank())
                ? personaRepository.findAll(pageable)
                : personaRepository.buscarPorNombre(texto.trim(), pageable);
        return PageResponse.desde(resultado.map(mapper::aPersona));
    }

    public PersonaResponse obtener(Long id) {
        return mapper.aPersona(obtenerEntidad(id));
    }

    public Persona obtenerEntidad(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Persona", id));
    }

    @Transactional
    public PersonaResponse crear(PersonaRequest solicitud) {
        String email = normalizar(solicitud.email());
        if (personaRepository.existsByEmailIgnoreCase(email)) {
            throw BusinessException.conflicto("Ya existe una persona registrada con el email " + email);
        }
        if (solicitud.dni() != null && !solicitud.dni().isBlank()
                && personaRepository.existsByDni(solicitud.dni())) {
            throw BusinessException.conflicto("Ya existe una persona registrada con el DNI " + solicitud.dni());
        }

        Persona persona = new Persona();
        aplicar(persona, solicitud);
        return mapper.aPersona(personaRepository.save(persona));
    }

    @Transactional
    public PersonaResponse actualizar(Long id, PersonaRequest solicitud) {
        Persona persona = obtenerEntidad(id);
        String email = normalizar(solicitud.email());
        personaRepository.findByEmailIgnoreCase(email)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw BusinessException.conflicto("El email " + email + " ya pertenece a otra persona");
                });

        aplicar(persona, solicitud);
        return mapper.aPersona(personaRepository.save(persona));
    }

    @Transactional
    public void eliminar(Long id) {
        Persona persona = obtenerEntidad(id);
        personaRepository.delete(persona);
        personaRepository.flush();
    }

    private void aplicar(Persona persona, PersonaRequest solicitud) {
        persona.setNombre(solicitud.nombre().trim());
        persona.setEmail(normalizar(solicitud.email()));
        persona.setDni(limpiar(solicitud.dni()));
        persona.setTelefono(limpiar(solicitud.telefono()));
        persona.setFechaNacimiento(solicitud.fechaNacimiento());
        persona.setEstado(solicitud.estado() == null ? EstadoRegistro.ACTIVO : solicitud.estado());
    }

    private static String normalizar(String texto) {
        return texto == null ? null : texto.trim().toLowerCase();
    }

    private static String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
