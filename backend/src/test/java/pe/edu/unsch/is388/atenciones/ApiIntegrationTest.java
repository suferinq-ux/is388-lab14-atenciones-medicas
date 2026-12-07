package pe.edu.unsch.is388.atenciones;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Atencion;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.repository.AtencionRepository;
import pe.edu.unsch.is388.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.is388.atenciones.repository.EspecialidadRepository;
import pe.edu.unsch.is388.atenciones.repository.PacienteRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de integracion de extremo a extremo sobre un servidor real en un
 * puerto aleatorio. Cubren autenticacion, autorizacion por rol, CRUD,
 * validaciones, paginacion y consultas personalizadas.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiIntegrationTest {

    private static final Pattern ID = Pattern.compile("\"id\":(\\d+)");

    @LocalServerPort
    private int puerto;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private AtencionRepository atencionRepository;

    @Autowired
    private EspecialidadRepository especialidadRepository;

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // ------------------------------------------------------------------
    // Autenticacion y autorizacion
    // ------------------------------------------------------------------

    @Test
    void loginConCredencialesValidasDevuelveTokenYrol() throws Exception {
        Respuesta respuesta = login("admin", "Admin123*");

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(respuesta.cuerpo()).contains("\"token\"", "\"rol\":\"ADMIN\"", "\"tipo\":\"Bearer\"");
    }

    @Test
    void loginConCredencialesInvalidasDevuelve401() throws Exception {
        Respuesta respuesta = login("admin", "clave-incorrecta");

        assertThat(respuesta.estado()).isEqualTo(401);
        assertThat(respuesta.cuerpo()).contains("Credenciales invalidas");
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        Respuesta respuesta = enviar("GET", "/api/atenciones", "token.falso.invalido", null);

        assertThat(respuesta.estado()).isEqualTo(401);
    }

    @Test
    void endpointProtegidoSinTokenDevuelve401() throws Exception {
        Respuesta respuesta = enviar("GET", "/api/atenciones", null, null);

        assertThat(respuesta.estado()).isEqualTo(401);
        assertThat(respuesta.cuerpo()).contains("No autenticado");
    }

    @Test
    void pacienteNoPuedeListarTodasLasAtenciones() throws Exception {
        String token = token("paciente", "Paciente123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones", token, null);

        assertThat(respuesta.estado()).isEqualTo(403);
        assertThat(respuesta.cuerpo()).contains("Acceso denegado");
    }

    @Test
    @Transactional
    void pacienteNoPuedeVerLaAtencionDeOtroPaciente() throws Exception {
        Long idAtencionDePaciente1 = atencionRepository.findAll().stream()
                .filter(a -> a.getPaciente().getPersona().getEmail().equals("paciente@clinica.test"))
                .map(Atencion::getId)
                .findFirst()
                .orElseThrow();
        String token = token("paciente2", "Paciente123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones/" + idAtencionDePaciente1, token, null);

        assertThat(respuesta.estado()).isEqualTo(403);
    }

    // ------------------------------------------------------------------
    // Consultas y paginacion
    // ------------------------------------------------------------------

    @Test
    void adminListaAtencionesPaginadas() throws Exception {
        String token = token("admin", "Admin123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones?page=0&size=2&sort=fecha,desc", token, null);

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(respuesta.cuerpo())
                .contains("\"contenido\"", "\"pagina\":0", "\"tamano\":2", "\"totalElementos\"");
    }

    @Test
    void pacienteConsultaSusPropiasAtenciones() throws Exception {
        String token = token("paciente", "Paciente123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones/mias?page=0&size=10", token, null);

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(respuesta.cuerpo()).contains("HC-2026-0001", "Jose Luis Ramos Paredes");
    }

    @Test
    void adminNoPuedeUsarElEndpointDeAtencionesPropias() throws Exception {
        String token = token("admin", "Admin123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones/mias", token, null);

        assertThat(respuesta.estado()).isEqualTo(403);
    }

    @Test
    void busquedaPersonalizadaPorFechaYMedico() throws Exception {
        Long medicoId = medicoConColegiatura("CMP-45871").getId();
        String token = token("admin", "Admin123*");
        String hoy = LocalDate.now().format(DateTimeFormatter.ISO_DATE);

        Respuesta respuesta = enviar(
                "GET", "/api/atenciones/buscar?fecha=" + hoy + "&medicoId=" + medicoId, token, null);

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(respuesta.cuerpo()).contains("Dolor precordial al esfuerzo");
    }

    @Test
    void busquedaSinFechaDevuelve422() throws Exception {
        String token = token("admin", "Admin123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones/buscar?medicoId=1", token, null);

        assertThat(respuesta.estado()).isEqualTo(422);
        assertThat(respuesta.cuerpo()).contains("fecha");
    }

    @Test
    void estadisticasPorEspecialidadUsanQueryPersonalizada() throws Exception {
        String token = token("admin", "Admin123*");

        Respuesta respuesta = enviar("GET", "/api/atenciones/estadisticas/por-especialidad", token, null);

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(respuesta.cuerpo()).contains("Cardiologia", "\"total\"");
    }

    // ------------------------------------------------------------------
    // CRUD y validaciones
    // ------------------------------------------------------------------

    @Test
    void flujoCompletoCrearActualizarYEliminarAtencion() throws Exception {
        Long pacienteId = pacienteConHistoria("HC-2026-0001").getId();
        Empleado medico = medicoConColegiatura("CMP-45871");
        String tokenMedico = token("medico", "Medico123*");
        String tokenAdmin = token("admin", "Admin123*");
        LocalDateTime fecha = LocalDateTime.now().plusDays(5).withHour(15).withMinute(0)
                .withSecond(0).withNano(0);

        String cuerpo = atencionJson(pacienteId, medico.getId(), null, fecha, "Dolor lumbar");
        Respuesta creada = enviar("POST", "/api/atenciones", tokenMedico, cuerpo);
        assertThat(creada.estado()).isEqualTo(201);
        assertThat(creada.cuerpo()).contains("Dolor lumbar", "\"estado\":\"REGISTRADA\"");
        Long id = extraerId(creada.cuerpo());

        Respuesta detalle = enviar("GET", "/api/atenciones/" + id, tokenAdmin, null);
        assertThat(detalle.estado()).isEqualTo(200);
        assertThat(detalle.cuerpo()).contains("HC-2026-0001", "Carlos Mendoza Rojas");

        String actualizado = atencionJson(pacienteId, medico.getId(), null, fecha, "Dolor lumbar agudo");
        Respuesta modificada = enviar("PUT", "/api/atenciones/" + id, tokenMedico, actualizado);
        assertThat(modificada.estado()).isEqualTo(200);
        assertThat(modificada.cuerpo()).contains("Dolor lumbar agudo");

        Respuesta borradoMedico = enviar("DELETE", "/api/atenciones/" + id, tokenMedico, null);
        assertThat(borradoMedico.estado()).isEqualTo(403);

        Respuesta borradoAdmin = enviar("DELETE", "/api/atenciones/" + id, tokenAdmin, null);
        assertThat(borradoAdmin.estado()).isEqualTo(204);

        Respuesta yaNoExiste = enviar("GET", "/api/atenciones/" + id, tokenAdmin, null);
        assertThat(yaNoExiste.estado()).isEqualTo(404);
    }

    @Test
    void validacionDeCamposObligatoriosDevuelve400ConDetalle() throws Exception {
        String token = token("admin", "Admin123*");

        Respuesta respuesta = enviar("POST", "/api/atenciones", token, "{}");

        assertThat(respuesta.estado()).isEqualTo(400);
        assertThat(respuesta.cuerpo()).contains("Datos invalidos", "\"errores\"",
                "\"motivo\"", "\"pacienteId\"", "\"medicoId\"", "\"fecha\"");
    }

    @Test
    void crearAtencionConPacienteInexistenteDevuelve404() throws Exception {
        Long medicoId = medicoConColegiatura("CMP-45871").getId();
        String token = token("admin", "Admin123*");
        String cuerpo = atencionJson(99999L, medicoId, null,
                LocalDateTime.now().plusDays(8), "Control");

        Respuesta respuesta = enviar("POST", "/api/atenciones", token, cuerpo);

        assertThat(respuesta.estado()).isEqualTo(404);
        assertThat(respuesta.cuerpo()).contains("Paciente");
    }

    @Test
    void medicoNoPuedeRegistrarAtencionDeOtroMedico() throws Exception {
        Long pacienteId = pacienteConHistoria("HC-2026-0001").getId();
        Long otroMedicoId = medicoConColegiatura("CMP-51234").getId();
        String token = token("medico", "Medico123*");
        String cuerpo = atencionJson(pacienteId, otroMedicoId, null,
                LocalDateTime.now().plusDays(9), "Control");

        Respuesta respuesta = enviar("POST", "/api/atenciones", token, cuerpo);

        assertThat(respuesta.estado()).isEqualTo(403);
        assertThat(respuesta.cuerpo()).contains("atenciones propias");
    }

    @Test
    void especialidadNoAsignadaAlMedicoDevuelve422() throws Exception {
        Long pacienteId = pacienteConHistoria("HC-2026-0001").getId();
        Empleado medico = medicoConColegiatura("CMP-45871");
        Long especialidadNoAsignada = especialidadRepository.findAll().stream()
                .filter(e -> e.getNombre().equals("Pediatria"))
                .findFirst()
                .orElseThrow()
                .getId();
        String token = token("admin", "Admin123*");
        String cuerpo = atencionJson(pacienteId, medico.getId(), especialidadNoAsignada,
                LocalDateTime.now().plusDays(10), "Control");

        Respuesta respuesta = enviar("POST", "/api/atenciones", token, cuerpo);

        assertThat(respuesta.estado()).isEqualTo(422);
        assertThat(respuesta.cuerpo()).contains("no esta asignada al medico");
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private Respuesta login(String usuario, String contrasena) throws IOException, InterruptedException {
        String cuerpo = """
                {"usuario":"%s","contrasena":"%s"}
                """.formatted(usuario, contrasena);
        return enviar("POST", "/api/auth/login", null, cuerpo);
    }

    private String token(String usuario, String contrasena) throws IOException, InterruptedException {
        Respuesta respuesta = login(usuario, contrasena);
        assertThat(respuesta.estado())
                .as("El login de %s debe responder 200", usuario)
                .isEqualTo(200);

        Matcher matcher = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(respuesta.cuerpo());
        assertThat(matcher.find()).as("La respuesta debe incluir un token").isTrue();
        return matcher.group(1);
    }

    private Respuesta enviar(String metodo, String ruta, String token, String cuerpo)
            throws IOException, InterruptedException {
        HttpRequest.Builder constructor = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + puerto + ruta))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        if (token != null) {
            constructor.header("Authorization", "Bearer " + token);
        }

        HttpRequest peticion = constructor.method(metodo, cuerpo == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Respuesta(respuesta.statusCode(), respuesta.body());
    }

    private String atencionJson(Long pacienteId, Long medicoId, Long especialidadId,
                                LocalDateTime fecha, String motivo) {
        String especialidad = especialidadId == null ? "null" : especialidadId.toString();
        return """
                {
                  "pacienteId": %d,
                  "medicoId": %d,
                  "especialidadId": %s,
                  "fecha": "%s",
                  "motivo": "%s",
                  "diagnostico": "Pendiente de evaluacion",
                  "observaciones": "Registrado desde la prueba de integracion",
                  "estado": "REGISTRADA",
                  "costo": 95.50
                }
                """.formatted(pacienteId, medicoId, especialidad,
                fecha.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), motivo);
    }

    private Paciente pacienteConHistoria(String historia) {
        List<Paciente> pacientes = pacienteRepository.findAll();
        return pacientes.stream()
                .filter(p -> p.getNumeroHistoriaClinica().equals(historia))
                .findFirst()
                .orElseThrow();
    }

    private Empleado medicoConColegiatura(String colegiatura) {
        return empleadoRepository.findByRol(RolSistema.MEDICO).stream()
                .filter(e -> colegiatura.equals(e.getCodigoColegiatura()))
                .findFirst()
                .orElseThrow();
    }

    private Long extraerId(String json) {
        Matcher matcher = ID.matcher(json);
        assertThat(matcher.find()).as("La respuesta debe incluir el id generado").isTrue();
        return Long.valueOf(matcher.group(1));
    }

    private record Respuesta(int estado, String cuerpo) {
    }
}
