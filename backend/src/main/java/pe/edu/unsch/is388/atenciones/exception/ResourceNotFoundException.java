package pe.edu.unsch.is388.atenciones.exception;

/** Recurso inexistente o referencia invalida dentro del dominio. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException de(String recurso, Object id) {
        return new ResourceNotFoundException(recurso + " no encontrado con id " + id);
    }
}
