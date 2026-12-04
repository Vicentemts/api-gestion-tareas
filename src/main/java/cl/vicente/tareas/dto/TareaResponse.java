package cl.vicente.tareas.dto;

import cl.vicente.tareas.modelo.EstadoTarea;
import cl.vicente.tareas.modelo.Tarea;
import java.time.LocalDate;

public record TareaResponse(Long id, String titulo, String descripcion, EstadoTarea estado, LocalDate fechaLimite) {

    public static TareaResponse desde(Tarea t) {
        return new TareaResponse(t.getId(), t.getTitulo(), t.getDescripcion(), t.getEstado(), t.getFechaLimite());
    }
}
