package pe.edu.unsch.is388.atenciones.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadRequest;
import pe.edu.unsch.is388.atenciones.dto.especialidad.EspecialidadResponse;
import pe.edu.unsch.is388.atenciones.service.EspecialidadService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
@Tag(name = "Especialidades", description = "Catalogo de especialidades medicas")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    public EspecialidadController(EspecialidadService especialidadService) {
        this.especialidadService = especialidadService;
    }

    @GetMapping
    @Operation(summary = "Listar especialidades",
            description = "Disponible para cualquier usuario autenticado.")
    public ResponseEntity<List<EspecialidadResponse>> listar(
            @RequestParam(defaultValue = "false") boolean soloActivas) {
        return ResponseEntity.ok(especialidadService.listar(soloActivas));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener especialidad por id")
    public ResponseEntity<EspecialidadResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(especialidadService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Registrar especialidad (ADMIN)")
    public ResponseEntity<EspecialidadResponse> crear(@Valid @RequestBody EspecialidadRequest solicitud) {
        EspecialidadResponse creada = especialidadService.crear(solicitud);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar especialidad (ADMIN)")
    public ResponseEntity<EspecialidadResponse> actualizar(@PathVariable Long id,
                                                           @Valid @RequestBody EspecialidadRequest solicitud) {
        return ResponseEntity.ok(especialidadService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar especialidad (ADMIN)",
            description = "Falla con 409 si esta asignada a medicos o usada en atenciones.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        especialidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
