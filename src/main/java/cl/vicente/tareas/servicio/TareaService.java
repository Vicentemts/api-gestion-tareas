package cl.vicente.tareas.servicio;

import cl.vicente.tareas.dto.TareaRequest;
import cl.vicente.tareas.dto.TareaResponse;
import cl.vicente.tareas.excepcion.RecursoNoEncontradoException;
import cl.vicente.tareas.modelo.EstadoTarea;
import cl.vicente.tareas.modelo.Tarea;
import cl.vicente.tareas.modelo.Usuario;
import cl.vicente.tareas.repositorio.TareaRepository;
import cl.vicente.tareas.repositorio.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lógica de negocio de las tareas. Cada usuario solo ve y modifica SUS tareas. */
@Service
@Transactional
public class TareaService {

    private final TareaRepository tareas;
    private final UsuarioRepository usuarios;

    public TareaService(TareaRepository tareas, UsuarioRepository usuarios) {
        this.tareas = tareas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<TareaResponse> listar(String email, EstadoTarea estado) {
        List<Tarea> resultado = estado == null
                ? tareas.findByUsuarioEmail(email)
                : tareas.findByUsuarioEmailAndEstado(email, estado);
        return resultado.stream().map(TareaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public TareaResponse obtener(String email, Long id) {
        return TareaResponse.desde(buscar(email, id));
    }

    public TareaResponse crear(String email, TareaRequest request) {
        Usuario usuario = usuarios.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Tarea tarea = new Tarea(request.titulo(), request.descripcion(), request.estado(),
                request.fechaLimite(), usuario);
        return TareaResponse.desde(tareas.save(tarea));
    }

    public TareaResponse actualizar(String email, Long id, TareaRequest request) {
        Tarea tarea = buscar(email, id);
        tarea.setTitulo(request.titulo());
        tarea.setDescripcion(request.descripcion());
        tarea.setEstado(request.estado() == null ? EstadoTarea.PENDIENTE : request.estado());
        tarea.setFechaLimite(request.fechaLimite());
        return TareaResponse.desde(tarea);
    }

    public void eliminar(String email, Long id) {
        tareas.delete(buscar(email, id));
    }

    private Tarea buscar(String email, Long id) {
        // Si la tarea existe pero es de otro usuario, también responde "no encontrada".
        return tareas.findByIdAndUsuarioEmail(id, email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tarea " + id + " no encontrada"));
    }
}
