package pe.edu.unsch.is388.atenciones.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentacion OpenAPI disponible en /swagger-ui.html. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        final String esquema = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gestion de Atenciones Medicas")
                        .version("1.0.0")
                        .description("""
                                Backend REST desarrollado con Java 25 y Spring Boot 4 para el
                                Laboratorio N. 14 de IS388 (UNSCH). Implementa MVC por capas,
                                JPA, validaciones, paginacion, consultas personalizadas y
                                seguridad con JWT y roles PACIENTE, MEDICO y ADMIN.
                                """)
                        .contact(new Contact()
                                .name("Alvizuri Taboada, Jose Carlos")
                                .email("301400567+suferinq-ux@users.noreply.github.com"))
                        .license(new License().name("Uso academico - UNSCH")))
                .components(new Components().addSecuritySchemes(esquema,
                        new SecurityScheme()
                                .name(esquema)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(esquema));
    }
}
