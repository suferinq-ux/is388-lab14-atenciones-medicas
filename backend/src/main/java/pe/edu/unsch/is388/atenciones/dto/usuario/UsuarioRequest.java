package pe.edu.unsch.is388.atenciones.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

/** Datos para crear una cuenta de acceso. */
public record UsuarioRequest(
        @NotNull(message = "La persona es obligatoria")
        Long personaId,

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 4, max = 60, message = "El usuario debe tener entre 4 y 60 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$",
                message = "El usuario solo admite letras, numeros, punto, guion y guion bajo")
        String usuario,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres")
        String contrasena,

        EstadoRegistro estado) {
}
