package cl.vicente.tareas.controlador;

import cl.vicente.tareas.dto.TareaRequest;
import cl.vicente.tareas.dto.TareaResponse;
import cl.vicente.tareas.modelo.EstadoTarea;
import cl.vicente.tareas.servicio.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tareas")
@Tag(name = "Tareas", description = "CRUD de tareas del usuario autenticado")
public class TareaController {

    private final TareaService service;

    public TareaController(TareaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista mis tareas (opcionalmente filtradas por estado)")
    public List<TareaResponse> listar(Principal principal,
                                      @RequestParam(required = false) EstadoTarea estado) {
        return service.listar(principal.getName(), estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una tarea por id")
    public TareaResponse obtener(Principal principal, @PathVariable Long id) {
        return service.obtener(principal.getName(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una tarea")
    public TareaResponse crear(Principal principal, @Valid @RequestBody TareaRequest request) {
        return service.crear(principal.getName(), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una tarea")
    public TareaResponse actualizar(Principal principal, @PathVariable Long id,
                                    @Valid @RequestBody TareaRequest request) {
        return service.actualizar(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una tarea")
    public void eliminar(Principal principal, @PathVariable Long id) {
        service.eliminar(principal.getName(), id);
    }
}
