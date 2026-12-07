package pe.edu.unsch.is388.atenciones.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.entity.Usuario;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;
import pe.edu.unsch.is388.atenciones.dto.usuario.UsuarioRequest;
import pe.edu.unsch.is388.atenciones.dto.usuario.UsuarioResponse;
import pe.edu.unsch.is388.atenciones.dto.usuario.UsuarioUpdateRequest;
import pe.edu.unsch.is388.atenciones.exception.BusinessException;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.mapper.DtoMapper;
import pe.edu.unsch.is388.atenciones.repository.UsuarioRepository;

import java.util.List;

/** Administracion de cuentas de acceso; nunca devuelve la contrasena. */
@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaService personaService;
    private final PasswordEncoder passwordEncoder;
    private final DtoMapper mapper;

    public UsuarioService(UsuarioRepository usuarioRepository, PersonaService personaService,
                          PasswordEncoder passwordEncoder, DtoMapper mapper) {
        this.usuarioRepository = usuarioRepository;
        this.personaService = personaService;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(mapper::aUsuario).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return mapper.aUsuario(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest solicitud) {
        String nombreUsuario = solicitud.usuario().trim();
        if (usuarioRepository.existsByUsuarioIgnoreCase(nombreUsuario)) {
            throw BusinessException.conflicto("El usuario '" + nombreUsuario + "' ya esta en uso");
        }
        if (usuarioRepository.existsByPersonaId(solicitud.personaId())) {
            throw BusinessException.conflicto("La persona ya tiene una cuenta de acceso asociada");
        }

        Persona persona = personaService.obtenerEntidad(solicitud.personaId());
        Usuario usuario = new Usuario(persona, nombreUsuario,
                passwordEncoder.encode(solicitud.contrasena()));
        usuario.setEstado(solicitud.estado() == null ? EstadoRegistro.ACTIVO : solicitud.estado());
        return mapper.aUsuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest solicitud) {
        Usuario usuario = buscar(id);
        if (solicitud.contrasena() != null && !solicitud.contrasena().isBlank()) {
            usuario.setContrasena(passwordEncoder.encode(solicitud.contrasena()));
        }
        if (solicitud.estado() != null) {
            usuario.setEstado(solicitud.estado());
        }
        return mapper.aUsuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.delete(buscar(id));
        usuarioRepository.flush();
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.de("Usuario", id));
    }
}
