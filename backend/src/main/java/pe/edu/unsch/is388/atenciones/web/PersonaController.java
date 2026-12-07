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
import pe.edu.unsch.is388.atenciones.dto.common.PageResponse;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaRequest;
import pe.edu.unsch.is388.atenciones.dto.persona.PersonaResponse;
import pe.edu.unsch.is388.atenciones.service.PersonaService;

import java.net.URI;

@RestController
@RequestMapping("/api/personas")
@Tag(name = "Personas", description = "CRUD de datos generales de personas (solo ADMIN)")
public class PersonaController {

    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }

    @GetMapping
    @Operation(summary = "Listar personas", description = "Paginado y con busqueda opcional por nombre.")
    public ResponseEntity<PageResponse<PersonaResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String texto) {
        return ResponseEntity.ok(personaService.listarPaginado(page, size, texto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener persona por id")
    public ResponseEntity<PersonaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(personaService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Registrar persona")
    public ResponseEntity<PersonaResponse> crear(@Valid @RequestBody PersonaRequest solicitud) {
        PersonaResponse creada = personaService.crear(solicitud);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar persona")
    public ResponseEntity<PersonaResponse> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody PersonaRequest solicitud) {
        return ResponseEntity.ok(personaService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar persona",
            description = "Falla con 409 si la persona tiene usuario, paciente o empleado asociado.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        personaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
