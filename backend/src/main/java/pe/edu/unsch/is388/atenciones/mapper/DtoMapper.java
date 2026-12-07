package pe.edu.unsch.is388.atenciones.mapper;

import org.springframework.stereotype.Component;
import pe.edu.unsch.is388.atenciones.domain.entity.Atencion;
import pe.edu.unsch.is388.atenciones.domain.entity.Empleado;
import pe.edu.unsch.is388.atenciones.domain.entity.Especialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.MedicoEspecialidad;
import pe.edu.unsch.is388.atenciones.domain.entity.Paciente;
import pe.edu.unsch.is388.atenciones.domain.entity.Persona;
import pe.edu.unsch.is388.atenciones.domain.entity.Usuario;
import pe.edu.unsch.is388.atenciones.dto.atencion.AtencionResponse;
import pe.edu.unsch.is388.atenciones.dto.atencion.MedicoResumen;
import pe.edu.unsch.is388.atenciones.dto.atencion.PacienteResumen;
import pe.edu.unsch.is388.atenciones.dto.empleado.EmpleadoResponse;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.medico.MedicoEspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.paciente.PacienteResponse;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaResponse;
import pe.edu.unsch.is388.atenciones.dto.usuario.UsuarioResponse;

/**
 * Traduccion explicita entre entidades JPA y DTOs. Se evita exponer entidades
 * directamente para no filtrar relaciones lazy ni datos sensibles.
 */
@Component
public class DtoMapper {

    public PersonaResponse aPersona(Persona persona) {
        if (persona == null) {
            return null;
        }
        return new PersonaResponse(
                persona.getId(),
                persona.getNombre(),
                persona.getEmail(),
                persona.getDni(),
                persona.getTelefono(),
                persona.getFechaNacimiento(),
                persona.getEstado(),
                persona.getCreadoEn());
    }

    public PacienteResponse aPaciente(Paciente paciente) {
        if (paciente == null) {
            return null;
        }
        return new PacienteResponse(
                paciente.getId(),
                aPersona(paciente.getPersona()),
                paciente.getRol().name(),
                paciente.getNumeroHistoriaClinica(),
                paciente.getGrupoSanguineo(),
                paciente.getAlergias(),
                paciente.getEstado(),
                paciente.getFechaRegistro());
    }

    public EmpleadoResponse aEmpleado(Empleado empleado) {
        if (empleado == null) {
            return null;
        }
        return new EmpleadoResponse(
                empleado.getId(),
                aPersona(empleado.getPersona()),
                empleado.getRol(),
                empleado.getCodigoEmpleado(),
                empleado.getCargo(),
                empleado.getCodigoColegiatura(),
                empleado.getFechaIngreso(),
                empleado.getEstado());
    }

    public EspecialidadResponse aEspecialidad(Especialidad especialidad) {
        if (especialidad == null) {
            return null;
        }
        return new EspecialidadResponse(
                especialidad.getId(),
                especialidad.getNombre(),
                especialidad.getDescripcion(),
                especialidad.getEstado());
    }

    public MedicoEspecialidadResponse aMedicoEspecialidad(MedicoEspecialidad asignacion) {
        return new MedicoEspecialidadResponse(
                asignacion.getId(),
                asignacion.getMedico().getId(),
                asignacion.getMedico().getPersona().getNombre(),
                asignacion.getEspecialidad().getId(),
                asignacion.getEspecialidad().getNombre(),
                asignacion.getEstado(),
                asignacion.getFechaAsignacion());
    }

    public UsuarioResponse aUsuario(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getPersona().getId(),
                usuario.getPersona().getNombre(),
                usuario.getUsuario(),
                usuario.getEstado(),
                usuario.getUltimoAcceso(),
                usuario.getCreadoEn());
    }

    public PacienteResumen aPacienteResumen(Paciente paciente) {
        return new PacienteResumen(
                paciente.getId(),
                paciente.getPersona().getNombre(),
                paciente.getPersona().getEmail(),
                paciente.getNumeroHistoriaClinica());
    }

    public MedicoResumen aMedicoResumen(Empleado medico) {
        return new MedicoResumen(
                medico.getId(),
                medico.getPersona().getNombre(),
                medico.getPersona().getEmail(),
                medico.getCodigoColegiatura());
    }

    public AtencionResponse aAtencion(Atencion atencion) {
        return new AtencionResponse(
                atencion.getId(),
                atencion.getFecha(),
                atencion.getMotivo(),
                atencion.getDiagnostico(),
                atencion.getObservaciones(),
                atencion.getEstado(),
                atencion.getCosto(),
                aPacienteResumen(atencion.getPaciente()),
                aMedicoResumen(atencion.getMedico()),
                aEspecialidad(atencion.getEspecialidad()),
                atencion.getCreadoEn(),
                atencion.getActualizadoEn());
    }
}
