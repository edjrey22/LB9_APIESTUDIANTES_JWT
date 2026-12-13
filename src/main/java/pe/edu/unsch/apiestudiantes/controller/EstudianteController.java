package pe.edu.unsch.apiestudiantes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unsch.apiestudiantes.model.Estudiante;
import pe.edu.unsch.apiestudiantes.service.EstudianteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/estudiantes")
@Tag(name = "Estudiantes", description = "CRUD protegido con JWT")
@SecurityRequirement(name = "bearerAuth")
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    // POST: Registrar estudiante (solo ADMIN)
    @Operation(summary = "Registrar estudiante (rol ADMIN)")
    @PostMapping
    public ResponseEntity<Estudiante> registrar(@Valid @RequestBody Estudiante estudiante) {
        Estudiante nuevo = service.registrar(estudiante);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // GET: Listar estudiantes (USER o ADMIN)
    @Operation(summary = "Listar estudiantes (rol USER o ADMIN)")
    @GetMapping
    public ResponseEntity<List<Estudiante>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET: Buscar estudiante por ID (USER o ADMIN)
    @Operation(summary = "Buscar estudiante por ID (rol USER o ADMIN)")
    @GetMapping("/{id}")
    public ResponseEntity<Estudiante> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // PUT: Actualizar estudiante (solo ADMIN)
    @Operation(summary = "Actualizar estudiante (rol ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<Estudiante> actualizar(@PathVariable Long id,
                                                 @Valid @RequestBody Estudiante estudiante) {
        return ResponseEntity.ok(service.actualizar(id, estudiante));
    }

    // DELETE: Eliminar estudiante (solo ADMIN)
    @Operation(summary = "Eliminar estudiante (rol ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
