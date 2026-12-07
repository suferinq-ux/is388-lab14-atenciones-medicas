package pe.edu.unsch.is388.atenciones.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.unsch.is388.atenciones.domain.enums.EstadoAtencion;
import pe.edu.unsch.is388.atenciones.dto.atencion.AtencionRequest;
import pe.edu.unsch.is388.atenciones.dto.atencion.AtencionResponse;
import pe.edu.unsch.is388.atenciones.dto.atencion.EstadoAtencionRequest;
import pe.edu.unsch.is388.atenciones.dto.atencion.EstadisticaEspecialidadResponse;
import pe.edu.unsch.is388.atenciones.dto.atencion.RankingMedicoResponse;
import pe.edu.unsch.is388.atenciones.dto.common.PageResponse;
import pe.edu.unsch.is388.atenciones.service.AtencionService;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atenciones")
@Tag(name = "Atenciones", description = "Registro y consulta de atenciones medicas")
public class AtencionController {

    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las atenciones (ADMIN)",
            description = "Paginado. Permite filtrar por medico, paciente, estado y rango de fechas.")
    public ResponseEntity<PageResponse<AtencionResponse>> listar(
            @RequestParam(required = false) Long medicoId,
            @RequestParam(required = false) Long pacienteId,
            @RequestParam(required = false) EstadoAtencion estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(atencionService.listar(
                medicoId, pacienteId, estado, desde, hasta, page, size, sort));
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis atenciones (PACIENTE)",
            description = "Devuelve unicamente las atenciones del paciente autenticado.")
    public ResponseEntity<PageResponse<AtencionResponse>> mias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(atencionService.misAtenciones(page, size));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar atenciones por fecha y medico (ADMIN/MEDICO)",
            description = "Consulta personalizada con @Query. El parametro fecha usa el formato yyyy-MM-dd.")
    public ResponseEntity<List<AtencionResponse>> buscar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long medicoId) {
        return ResponseEntity.ok(atencionService.buscarPorFecha(fecha, medicoId));
    }

    @GetMapping("/estadisticas/por-especialidad")
    @Operation(summary = "Estadisticas por especialidad (ADMIN)")
    public ResponseEntity<List<EstadisticaEspecialidadResponse>> porEspecialidad() {
        return ResponseEntity.ok(atencionService.estadisticasPorEspecialidad());
    }

    @GetMapping("/ranking-medicos")
    @Operation(summary = "Ranking de atenciones por medico (ADMIN)")
    public ResponseEntity<List<RankingMedicoResponse>> ranking() {
        return ResponseEntity.ok(atencionService.rankingPorMedico());
    }

    @GetMapping("/paciente/{pacienteId}/total")
    @Operation(summary = "Total facturado a un paciente (ADMIN/MEDICO)")
    public ResponseEntity<Map<String, Object>> totalPaciente(@PathVariable Long pacienteId) {
        BigDecimal total = atencionService.totalFacturadoPaciente(pacienteId);
        return ResponseEntity.ok(Map.of(
                "pacienteId", pacienteId,
                "totalFacturado", total));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener atencion por id",
            description = "ADMIN ve todas; MEDICO solo las suyas; PACIENTE solo las propias.")
    public ResponseEntity<AtencionResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(atencionService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Registrar atencion (ADMIN/MEDICO)",
            description = "Un medico solo puede registrar atenciones a su nombre.")
    public ResponseEntity<AtencionResponse> crear(@Valid @RequestBody AtencionRequest solicitud) {
        AtencionResponse creada = atencionService.crear(solicitud);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar atencion (ADMIN/MEDICO)")
    public ResponseEntity<AtencionResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody AtencionRequest solicitud) {
        return ResponseEntity.ok(atencionService.actualizar(id, solicitud));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de la atencion (ADMIN/MEDICO)")
    public ResponseEntity<AtencionResponse> cambiarEstado(@PathVariable Long id,
                                                          @Valid @RequestBody EstadoAtencionRequest solicitud) {
        return ResponseEntity.ok(atencionService.cambiarEstado(id, solicitud.estado()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar atencion (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        atencionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
