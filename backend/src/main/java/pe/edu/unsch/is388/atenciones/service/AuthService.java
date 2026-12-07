package pe.edu.unsch.is388.atenciones.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Usuario;
import pe.edu.unsch.is388.atenciones.dto.auth.LoginRequest;
import pe.edu.unsch.is388.atenciones.dto.auth.LoginResponse;
import pe.edu.unsch.is388.atenciones.dto.auth.UsuarioAutenticadoResponse;
import pe.edu.unsch.is388.atenciones.exception.ResourceNotFoundException;
import pe.edu.unsch.is388.atenciones.repository.UsuarioRepository;
import pe.edu.unsch.is388.atenciones.security.JwtService;
import pe.edu.unsch.is388.atenciones.security.SecurityUtils;
import pe.edu.unsch.is388.atenciones.security.UsuarioPrincipal;

import java.time.Instant;

/** Autenticacion de usuarios y emision de tokens JWT. */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginResponse login(LoginRequest solicitud) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        solicitud.usuario().trim(), solicitud.contrasena()));
        UsuarioPrincipal principal = (UsuarioPrincipal) autenticacion.getPrincipal();

        Usuario usuario = usuarioRepository.findByUsuarioIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        usuario.setUltimoAcceso(Instant.now());
        usuarioRepository.save(usuario);

        String token = jwtService.generar(principal);
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.segundosDeVigencia(),
                jwtService.expiracion(),
                new UsuarioAutenticadoResponse(
                        principal.getIdUsuario(),
                        principal.getIdPersona(),
                        principal.getIdPaciente(),
                        principal.getIdEmpleado(),
                        principal.getUsername(),
                        principal.getNombre(),
                        usuario.getPersona().getEmail(),
                        principal.getRol().name()));
    }

    @Transactional(readOnly = true)
    public UsuarioAutenticadoResponse perfilActual() {
        UsuarioPrincipal principal = SecurityUtils.actual();
        Usuario usuario = usuarioRepository.findByUsuarioIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return new UsuarioAutenticadoResponse(
                principal.getIdUsuario(),
                principal.getIdPersona(),
                principal.getIdPaciente(),
                principal.getIdEmpleado(),
                principal.getUsername(),
                principal.getNombre(),
                usuario.getPersona().getEmail(),
                principal.getRol().name());
    }

    /** Utilidad para pruebas y para el endpoint de cambio de contrasena. */
    public String cifrar(String contrasena) {
        return passwordEncoder.encode(contrasena);
    }
}
