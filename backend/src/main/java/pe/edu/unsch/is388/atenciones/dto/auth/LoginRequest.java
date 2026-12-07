package pe.edu.unsch.is388.atenciones.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Credenciales enviadas por el cliente en POST /api/auth/login. */
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 60, message = "El usuario no debe superar los 60 caracteres")
        String usuario,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(max = 100, message = "La contrasena no debe superar los 100 caracteres")
        String contrasena) {
}
