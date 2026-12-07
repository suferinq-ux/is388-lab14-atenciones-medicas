package pe.edu.unsch.is388.atenciones.repository.projection;

/** Proyeccion del ranking de atenciones por medico. */
public interface AtencionPorMedicoView {

    Long getMedicoId();

    String getMedico();

    Long getTotal();
}
