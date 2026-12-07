package pe.edu.unsch.is388.atenciones.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion de regla de negocio con un codigo HTTP asociado. Permite que los
 * servicios expresen errores como "la especialidad no pertenece al medico"
 * (422) o "ya existe una atencion con esos datos" (409).
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public BusinessException(String message) {
        this(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static BusinessException conflicto(String message) {
        return new BusinessException(message, HttpStatus.CONFLICT);
    }

    public static BusinessException noProcesable(String message) {
        return new BusinessException(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
