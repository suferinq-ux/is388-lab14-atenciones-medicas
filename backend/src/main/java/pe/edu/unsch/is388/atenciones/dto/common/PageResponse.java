package pe.edu.unsch.is388.atenciones.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envoltorio estable para respuestas paginadas. Evita exponer la estructura
 * interna de Spring Data y facilita su consumo desde un frontend.
 */
public record PageResponse<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas,
        boolean ultima) {

    public static <T> PageResponse<T> desde(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}
