package pe.edu.unsch.is388.atenciones.security;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.entity.Usuario;
import pe.edu.unsch.is388.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.is388.atenciones.repository.PacienteRepository;
import pe.edu.unsch.is388.atenciones.repository.UsuarioRepository;

import java.util.Optional;

/**
 * Resuelve las credenciales y el rol efectivo del usuario. El rol no se guarda
 * duplicado en {@code usuario}: se deduce del paciente o empleado asociado a la
 * persona, de modo que la fuente de verdad sea el modelo de datos.
 */
@Service
@Transactional(readOnly = true)
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final EmpleadoRepository empleadoRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository,
                                 PacienteRepository pacienteRepository,
                                 EmpleadoRepository empleadoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsuarioIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales invalidas"));

        if (!usuario.estaActivo() || !usuario.getPersona().estaActivo()) {
            throw new DisabledException("La cuenta se encuentra inactiva");
        }

        Long personaId = usuario.getPersona().getId();
        Optional<Paciente> paciente = pacienteRepository.findByPersonaId(personaId);
        if (paciente.isPresent() && paciente.get().estaActivo()) {
            return construir(usuario, paciente.get().getId(), null,
                    pe.edu.unsch.is388.atenciones.domain.enums.RolSistema.PACIENTE);
        }

        Optional<Empleado> empleado = empleadoRepository.findByPersonaId(personaId);
        if (empleado.isPresent() && empleado.get().estaActivo()) {
            return construir(usuario, null, empleado.get().getId(), empleado.get().getRol());
        }

        throw new DisabledException("El usuario no tiene un rol activo asignado");
    }

    private UsuarioPrincipal construir(Usuario usuario, Long pacienteId, Long empleadoId,
                                       pe.edu.unsch.is388.atenciones.domain.enums.RolSistema rol) {
        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getPersona().getId(),
                pacienteId,
                empleadoId,
                usuario.getPersona().getNombre(),
                usuario.getUsuario(),
                usuario.getContrasena(),
                rol,
                usuario.estaActivo());
    }
}
