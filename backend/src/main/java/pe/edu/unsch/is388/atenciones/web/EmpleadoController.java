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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.unsch.is388.atenciones.dto.empleado.EmpleadoRequest;
import pe.edu.unsch.is388.atenciones.dto.empleado.EmpleadoResponse;
import pe.edu.unsch.is388.atenciones.service.EmpleadoService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Empleados", description = "Gestion de empleados ADMIN y MEDICO (solo ADMIN)")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    @Operation(summary = "Listar empleados")
    public ResponseEntity<List<EmpleadoResponse>> listar() {
        return ResponseEntity.ok(empleadoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener empleado por id")
    public ResponseEntity<EmpleadoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Registrar empleado",
            description = "Si el rol es MEDICO el codigo de colegiatura es obligatorio.")
    public ResponseEntity<EmpleadoResponse> crear(@Valid @RequestBody EmpleadoRequest solicitud) {
        EmpleadoResponse creado = empleadoService.crear(solicitud);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar empleado")
    public ResponseEntity<EmpleadoResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody EmpleadoRequest solicitud) {
        return ResponseEntity.ok(empleadoService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar empleado",
            description = "Falla con 409 si el empleado tiene atenciones o especialidades asignadas.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        empleadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
