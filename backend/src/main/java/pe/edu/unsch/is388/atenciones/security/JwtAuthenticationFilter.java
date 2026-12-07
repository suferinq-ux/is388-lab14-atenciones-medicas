package pe.edu.unsch.is388.atenciones.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;

import java.io.IOException;

/**
 * Filtro que valida el token JWT de la cabecera Authorization y publica la
 * autenticacion en el contexto de Spring Security. No consulta la base de
 * datos: los datos necesarios viajan firmados dentro del token.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera == null || !cabecera.startsWith(PREFIJO)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cabecera.substring(PREFIJO.length()).trim();
        try {
            Claims claims = jwtService.parsear(token);
            UsuarioPrincipal principal = new UsuarioPrincipal(
                    numero(claims, "uid"),
                    numero(claims, "pid"),
                    numero(claims, "pacienteId"),
                    numero(claims, "empleadoId"),
                    claims.get("nombre", String.class),
                    claims.getSubject(),
                    "",
                    RolSistema.valueOf(claims.get("rol", String.class)),
                    true);

            UsernamePasswordAuthenticationToken autenticacion =
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
        } catch (JwtException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
            log.debug("Token JWT invalido: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private static Long numero(Claims claims, String nombre) {
        Object valor = claims.get(nombre);
        return valor instanceof Number numero ? numero.longValue() : null;
    }
}
