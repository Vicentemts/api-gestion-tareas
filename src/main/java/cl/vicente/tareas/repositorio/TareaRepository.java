package cl.vicente.tareas.repositorio;

import cl.vicente.tareas.modelo.EstadoTarea;
import cl.vicente.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByUsuarioEmail(String email);

    List<Tarea> findByUsuarioEmailAndEstado(String email, EstadoTarea estado);

    Optional<Tarea> findByIdAndUsuarioEmail(Long id, String email);
}
