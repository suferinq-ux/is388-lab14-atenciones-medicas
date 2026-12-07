package pe.edu.unsch.is388.atenciones.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;

import java.util.Collection;
import java.util.List;

/**
 * Principal autenticado. Transporta los identificadores que necesitan las
 * reglas de autorizacion (paciente o empleado) sin consultar la base de datos
 * en cada peticion.
 */
public class UsuarioPrincipal implements UserDetails {

    private final Long idUsuario;
    private final Long idPersona;
    private final Long idPaciente;
    private final Long idEmpleado;
    private final String nombre;
    private final String username;
    private final String password;
    private final RolSistema rol;
    private final boolean enabled;

    public UsuarioPrincipal(Long idUsuario, Long idPersona, Long idPaciente, Long idEmpleado,
                            String nombre, String username, String password,
                            RolSistema rol, boolean enabled) {
        this.idUsuario = idUsuario;
        this.idPersona = idPersona;
        this.idPaciente = idPaciente;
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.enabled = enabled;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public Long getIdPersona() {
        return idPersona;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public Long getIdEmpleado() {
        return idEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public RolSistema getRol() {
        return rol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
