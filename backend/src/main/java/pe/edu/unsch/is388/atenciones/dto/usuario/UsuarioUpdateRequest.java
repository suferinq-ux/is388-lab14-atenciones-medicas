package pe.edu.unsch.is388.atenciones.dto.usuario;

import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

/** Actualizacion de una cuenta. La contrasena solo se cambia si se envia. */
public record UsuarioUpdateRequest(
        @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres")
        String contrasena,

        EstadoRegistro estado) {
}
