package pe.edu.unsch.is388.atenciones.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsch.is388.atenciones.dto.auth.LoginRequest;
import pe.edu.unsch.is388.atenciones.dto.auth.LoginResponse;
import pe.edu.unsch.is388.atenciones.dto.auth.UsuarioAutenticadoResponse;
import pe.edu.unsch.is388.atenciones.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Login con JWT y perfil del usuario autenticado")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion",
            description = "Valida las credenciales y devuelve un token JWT con el rol del usuario.")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest solicitud) {
        return ResponseEntity.ok(authService.login(solicitud));
    }

    @GetMapping("/me")
    @Operation(summary = "Perfil del usuario autenticado",
            description = "Devuelve los datos del usuario y sus identificadores de paciente o empleado.")
    public ResponseEntity<UsuarioAutenticadoResponse> perfil() {
        return ResponseEntity.ok(authService.perfilActual());
    }
}
