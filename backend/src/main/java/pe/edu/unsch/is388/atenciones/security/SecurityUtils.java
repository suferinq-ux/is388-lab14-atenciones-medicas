package pe.edu.unsch.is388.atenciones.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Acceso al usuario autenticado desde servicios y controladores. */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UsuarioPrincipal actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !(autenticacion.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AccessDeniedException("No hay un usuario autenticado en el contexto");
        }
        return principal;
    }

    public static boolean esAdmin() {
        return actual().getRol() == pe.edu.unsch.is388.atenciones.domain.enums.RolSistema.ADMIN;
    }

    public static boolean esMedico() {
        return actual().getRol() == pe.edu.unsch.is388.atenciones.domain.enums.RolSistema.MEDICO;
    }

    public static boolean esPaciente() {
        return actual().getRol() == pe.edu.unsch.is388.atenciones.domain.enums.RolSistema.PACIENTE;
    }
}
