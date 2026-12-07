package pe.edu.unsch.is388.atenciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada de la API de gestion de atenciones medicas.
 *
 * <p>Proyecto desarrollado para el Laboratorio N. 14 (Examen Final) del curso
 * IS388 Construccion y Evolucion de Software de la UNSCH.</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AtencionesMedicasApplication {

    public static void main(String[] args) {
        SpringApplication.run(AtencionesMedicasApplication.class, args);
    }
}
