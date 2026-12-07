package pe.edu.unsch.is388.atenciones.dto.persona;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoRegistro;

import java.time.LocalDate;

/** Datos de entrada para crear o actualizar una persona. */
public record PersonaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar los 120 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato valido")
        @Size(max = 150, message = "El email no debe superar los 150 caracteres")
        String email,

        @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener exactamente 8 digitos")
        String dni,

        @Size(max = 20, message = "El telefono no debe superar los 20 caracteres")
        String telefono,

        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        EstadoRegistro estado) {
}
