package pe.edu.unsch.is388.atenciones.dto.atencion;

/** Fila del ranking de atenciones por medico. */
public record RankingMedicoResponse(
        Long medicoId,
        String medico,
        Long total) {
}
