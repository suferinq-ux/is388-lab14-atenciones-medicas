package pe.edu.unsch.is388.atenciones.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.is388.atenciones.domain.entity.Atencion;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.MedicoEspecialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.entity.Usuario;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;
import pe.edu.unsch.is388.atenciones.domain.enums.RolSistema;
import pe.edu.unsch.is388.atenciones.repository.AtencionRepository;
import pe.edu.unsch.is388.atenciones.repository.EmpleadoRepository;
import pe.edu.unsch.is388.atenciones.repository.EspecialidadRepository;
import pe.edu.unsch.is388.atenciones.repository.MedicoEspecialidadRepository;
import pe.edu.unsch.is388.atenciones.repository.PacienteRepository;
import pe.edu.unsch.is388.atenciones.repository.PersonaRepository;
import pe.edu.unsch.is388.atenciones.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Datos de demostracion para la revision del laboratorio. Solo se ejecuta si la
 * base esta vacia y la bandera app.seed.enabled esta activa.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final EspecialidadRepository especialidadRepository;
    private final MedicoEspecialidadRepository medicoEspecialidadRepository;
    private final AtencionRepository atencionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(PersonaRepository personaRepository, UsuarioRepository usuarioRepository,
                           PacienteRepository pacienteRepository, EmpleadoRepository empleadoRepository,
                           EspecialidadRepository especialidadRepository,
                           MedicoEspecialidadRepository medicoEspecialidadRepository,
                           AtencionRepository atencionRepository,
                           PasswordEncoder passwordEncoder) {
        this.personaRepository = personaRepository;
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.especialidadRepository = especialidadRepository;
        this.medicoEspecialidadRepository = medicoEspecialidadRepository;
        this.atencionRepository = atencionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            log.info("Datos de demostracion ya presentes; no se vuelve a sembrar la base.");
            return;
        }

        // --- Personas ---
        Persona pAdmin = persona("Lucia Quispe Huaman", "admin@clinica.test", "70000001",
                "966111222", LocalDate.of(1985, 3, 12));
        Persona pMedico = persona("Carlos Mendoza Rojas", "medico@clinica.test", "70000002",
                "966222333", LocalDate.of(1979, 7, 25));
        Persona pMedico2 = persona("Ana Torres Vega", "medico2@clinica.test", "70000003",
                "966333444", LocalDate.of(1988, 11, 4));
        Persona pPaciente = persona("Jose Luis Ramos Paredes", "paciente@clinica.test", "70000004",
                "966444555", LocalDate.of(1994, 1, 18));
        Persona pPaciente2 = persona("Maria Fernanda Castro Diaz", "paciente2@clinica.test", "70000005",
                "966555666", LocalDate.of(2001, 9, 30));

        // --- Cuentas ---
        usuario(pAdmin, "admin", "Admin123*");
        usuario(pMedico, "medico", "Medico123*");
        usuario(pMedico2, "medico2", "Medico123*");
        usuario(pPaciente, "paciente", "Paciente123*");
        usuario(pPaciente2, "paciente2", "Paciente123*");

        // --- Pacientes ---
        Paciente paciente = paciente(pPaciente, "HC-2026-0001", "O+", "Penicilina");
        Paciente paciente2 = paciente(pPaciente2, "HC-2026-0002", "A-", "Ninguna");

        // --- Empleados ---
        Empleado admin = empleado(pAdmin, RolSistema.ADMIN, "EMP-0001",
                "Administrador del sistema", null);
        Empleado medico = empleado(pMedico, RolSistema.MEDICO, "EMP-0002",
                "Medico cardiologo", "CMP-45871");
        Empleado medico2 = empleado(pMedico2, RolSistema.MEDICO, "EMP-0003",
                "Medica pediatra", "CMP-51234");

        // --- Especialidades y asignaciones N:M ---
        Especialidad general = especialidad("Medicina General",
                "Atencion primaria y consulta ambulatoria");
        Especialidad cardiologia = especialidad("Cardiologia",
                "Diagnostico y tratamiento de enfermedades cardiovasculares");
        Especialidad pediatria = especialidad("Pediatria",
                "Atencion integral de ninos y adolescentes");
        Especialidad dermatologia = especialidad("Dermatologia",
                "Enfermedades de la piel, cabello y unas");
        especialidad("Traumatologia", "Lesiones del aparato locomotor");

        asignar(medico, general);
        asignar(medico, cardiologia);
        asignar(medico2, pediatria);
        asignar(medico2, dermatologia);

        // --- Atenciones de ejemplo (fechas relativas para las pruebas) ---
        LocalDate hoy = LocalDate.now();
        atencion(paciente, medico, cardiologia, hoy.atTime(9, 0),
                "Dolor precordial al esfuerzo", "Angina estable",
                "Se solicita prueba de esfuerzo", EstadoAtencion.ATENDIDA, "120.00");
        atencion(paciente, medico, general, hoy.atTime(11, 30),
                "Control de presion arterial", "Hipertension controlada",
                "Continuar tratamiento", EstadoAtencion.REGISTRADA, "80.00");
        atencion(paciente2, medico2, pediatria, hoy.minusDays(1).atTime(10, 15),
                "Fiebre y malestar general", "Infeccion viral aguda",
                "Hidratacion y reposo", EstadoAtencion.ATENDIDA, "90.00");
        atencion(paciente2, medico2, dermatologia, hoy.minusDays(3).atTime(16, 45),
                "Erupcion cutanea en brazos", "Dermatitis de contacto",
                "Evitar alérgeno y crema topica", EstadoAtencion.ATENDIDA, "110.00");
        atencion(paciente, medico, cardiologia, hoy.minusDays(7).atTime(8, 30),
                "Palpitaciones nocturnas", "Arritmia leve",
                "Monitoreo con Holter", EstadoAtencion.ATENDIDA, "150.00");
        atencion(paciente, medico, general, hoy.minusDays(15).atTime(12, 0),
                "Chequeo general anual", "Paciente sano",
                "Sin observaciones", EstadoAtencion.CANCELADA, "70.00");

        log.info("""
                
                ============================================================
                 DATOS DE DEMOSTRACION CARGADOS
                 admin     / Admin123*     -> rol ADMIN
                 medico    / Medico123*    -> rol MEDICO (Carlos Mendoza)
                 medico2   / Medico123*    -> rol MEDICO (Ana Torres)
                 paciente  / Paciente123*  -> rol PACIENTE (Jose Luis Ramos)
                 paciente2 / Paciente123*  -> rol PACIENTE (Maria Castro)
                 Paciente 1 id={} | Medico 1 id={} | Paciente 2 id={} | Medico 2 id={}
                ============================================================
                """, paciente.getId(), medico.getId(), paciente2.getId(), medico2.getId());
    }

    private Persona persona(String nombre, String email, String dni, String telefono, LocalDate nacimiento) {
        Persona persona = new Persona(nombre, email);
        persona.setDni(dni);
        persona.setTelefono(telefono);
        persona.setFechaNacimiento(nacimiento);
        return personaRepository.save(persona);
    }

    private void usuario(Persona persona, String nombreUsuario, String contrasena) {
        usuarioRepository.save(new Usuario(persona, nombreUsuario, passwordEncoder.encode(contrasena)));
    }

    private Paciente paciente(Persona persona, String historia, String grupo, String alergias) {
        Paciente paciente = new Paciente(persona, historia);
        paciente.setGrupoSanguineo(grupo);
        paciente.setAlergias(alergias);
        paciente.setFechaRegistro(LocalDate.now().minusMonths(3));
        return pacienteRepository.save(paciente);
    }

    private Empleado empleado(Persona persona, RolSistema rol, String codigo, String cargo,
                              String colegiatura) {
        Empleado empleado = new Empleado(persona, rol, codigo);
        empleado.setCargo(cargo);
        empleado.setCodigoColegiatura(colegiatura);
        empleado.setFechaIngreso(LocalDate.now().minusYears(2));
        return empleadoRepository.save(empleado);
    }

    private Especialidad especialidad(String nombre, String descripcion) {
        return especialidadRepository.save(new Especialidad(nombre, descripcion));
    }

    private void asignar(Empleado medico, Especialidad especialidad) {
        MedicoEspecialidad asignacion = new MedicoEspecialidad(medico, especialidad);
        asignacion.setFechaAsignacion(LocalDate.now().minusMonths(6));
        medicoEspecialidadRepository.save(asignacion);
    }

    private void atencion(Paciente paciente, Empleado medico, Especialidad especialidad,
                          LocalDateTime fecha, String motivo, String diagnostico,
                          String observaciones, EstadoAtencion estado, String costo) {
        Atencion atencion = new Atencion();
        atencion.setPaciente(paciente);
        atencion.setMedico(medico);
        atencion.setEspecialidad(especialidad);
        atencion.setFecha(fecha);
        atencion.setMotivo(motivo);
        atencion.setDiagnostico(diagnostico);
        atencion.setObservaciones(observaciones);
        atencion.setEstado(estado);
        atencion.setCosto(new BigDecimal(costo));
        atencionRepository.save(atencion);
    }
}
