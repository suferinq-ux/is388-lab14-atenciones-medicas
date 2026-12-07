package pe.edu.unsch.is388.atenciones.dto.auth;

/** Datos del usuario autenticado que viajan en el token y en /api/auth/me. */
public record UsuarioAutenticadoResponse(
        Long idUsuario,
        Long personaId,
        Long pacienteId,
        Long empleadoId,
        String usuario,
        String nombre,
        String email,
        String rol) {
}
