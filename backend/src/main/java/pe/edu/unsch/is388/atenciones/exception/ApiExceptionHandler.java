package pe.edu.unsch.is388.atenciones.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de errores. Todas las respuestas usan el formato
 * ProblemDetail (RFC 7807), lo que facilita el consumo desde Postman o un
 * frontend y evita filtrar trazas internas.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> recursoNoEncontrado(ResourceNotFoundException ex,
                                                             HttpServletRequest request) {
        return respuesta(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> reglaDeNegocio(BusinessException ex,
                                                        HttpServletRequest request) {
        return respuesta(ex.getStatus(), "Regla de negocio", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validacion(MethodArgumentNotValidException ex,
                                                    HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "La peticion contiene campos invalidos o incompletos.");
        detalle.setTitle("Datos invalidos");
        detalle.setInstance(URI.create(request.getRequestURI()));
        detalle.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(detalle);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> jsonInvalido(HttpMessageNotReadableException ex,
                                                      HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "JSON invalido",
                "El cuerpo de la peticion no es un JSON valido o contiene un valor no permitido.",
                request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> parametroInvalido(MethodArgumentTypeMismatchException ex,
                                                           HttpServletRequest request) {
        return respuesta(HttpStatus.BAD_REQUEST, "Parametro invalido",
                "El parametro '%s' tiene un valor no valido.".formatted(ex.getName()), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> integridad(DataIntegrityViolationException ex,
                                                    HttpServletRequest request) {
        log.warn("Conflicto de integridad: {}", ex.getMessage());
        return respuesta(HttpStatus.CONFLICT, "Conflicto de datos",
                "La operacion viola una restriccion de integridad (registro duplicado o referencia en uso).",
                request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> accesoDenegado(AccessDeniedException ex,
                                                        HttpServletRequest request) {
        return respuesta(HttpStatus.FORBIDDEN, "Acceso denegado", ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> autenticacion(AuthenticationException ex,
                                                       HttpServletRequest request) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Credenciales invalidas",
                "Usuario o contrasena incorrectos, o la cuenta se encuentra inactiva.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> errorInesperado(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "Ocurrio un error inesperado. Consulte los logs del servidor.", request);
    }

    private ResponseEntity<ProblemDetail> respuesta(HttpStatus estado, String titulo,
                                                    String detalle, HttpServletRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(estado).body(problema);
    }
}
