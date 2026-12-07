package pe.edu.unsch.is388.atenciones.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsch.is388.atenciones.dto.medico.AsignarEspecialidadRequest;
import pe.edu.unsch.is388.atenciones.dto.medico.MedicoEspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.medico.MedicoResponse;
import pe.edu.unsch.is388.atenciones.service.EmpleadoService;
import pe.edu.unsch.is388.atenciones.service.MedicoService;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
@Tag(name = "Medicos", description = "Catalogo de medicos y sus especialidades")
public class MedicoController {

    private final EmpleadoService empleadoService;
    private final MedicoService medicoService;

    public MedicoController(EmpleadoService empleadoService, MedicoService medicoService) {
        this.empleadoService = empleadoService;
        this.medicoService = medicoService;
    }

    @GetMapping
    @Operation(summary = "Listar medicos con sus especialidades")
    public ResponseEntity<List<MedicoResponse>> listar() {
        return ResponseEntity.ok(empleadoService.listarMedicos());
    }

    @GetMapping("/{id}/especialidades")
    @Operation(summary = "Listar especialidades de un medico")
    public ResponseEntity<List<MedicoEspecialidadResponse>> especialidades(@PathVariable Long id) {
        return ResponseEntity.ok(medicoService.listarEspecialidades(id));
    }

    @PostMapping("/{id}/especialidades")
    @Operation(summary = "Asignar especialidad a un medico (ADMIN)")
    public ResponseEntity<MedicoEspecialidadResponse> asignar(
            @PathVariable Long id,
            @Valid @RequestBody AsignarEspecialidadRequest solicitud) {
        return ResponseEntity.ok(medicoService.asignar(id, solicitud.especialidadId()));
    }

    @DeleteMapping("/{id}/especialidades/{especialidadId}")
    @Operation(summary = "Retirar especialidad de un medico (ADMIN)")
    public ResponseEntity<Void> retirar(@PathVariable Long id, @PathVariable Long especialidadId) {
        medicoService.retirar(id, especialidadId);
        return ResponseEntity.noContent().build();
    }
}
