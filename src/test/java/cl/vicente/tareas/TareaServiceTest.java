package cl.vicente.tareas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.vicente.tareas.dto.TareaRequest;
import cl.vicente.tareas.dto.TareaResponse;
import cl.vicente.tareas.excepcion.RecursoNoEncontradoException;
import cl.vicente.tareas.modelo.EstadoTarea;
import cl.vicente.tareas.modelo.Tarea;
import cl.vicente.tareas.modelo.Usuario;
import cl.vicente.tareas.repositorio.TareaRepository;
import cl.vicente.tareas.repositorio.UsuarioRepository;
import cl.vicente.tareas.servicio.TareaService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    private static final String EMAIL = "vicente@correo.cl";

    @Mock
    private TareaRepository tareas;

    @Mock
    private UsuarioRepository usuarios;

    @InjectMocks
    private TareaService service;

    @Test
    void crearGuardaLaTareaConEstadoPendienteSiNoSeIndica() {
        Usuario usuario = new Usuario(EMAIL, "hash");
        when(usuarios.findByEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(tareas.save(any(Tarea.class))).thenAnswer(inv -> inv.getArgument(0));

        TareaResponse respuesta = service.crear(EMAIL, new TareaRequest("Estudiar", null, null, null));

        assertThat(respuesta.titulo()).isEqualTo("Estudiar");
        assertThat(respuesta.estado()).isEqualTo(EstadoTarea.PENDIENTE);
    }

    @Test
    void listarSinFiltroDevuelveTodasLasTareasDelUsuario() {
        Usuario usuario = new Usuario(EMAIL, "hash");
        when(tareas.findByUsuarioEmail(EMAIL)).thenReturn(List.of(
                new Tarea("A", null, null, null, usuario),
                new Tarea("B", null, EstadoTarea.COMPLETADA, null, usuario)));

        assertThat(service.listar(EMAIL, null)).hasSize(2);
    }

    @Test
    void obtenerLanzaExcepcionSiLaTareaNoExisteOEsDeOtroUsuario() {
        when(tareas.findByIdAndUsuarioEmail(99L, EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(EMAIL, 99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void eliminarBorraLaTareaEncontrada() {
        Tarea tarea = new Tarea("A", null, null, null, new Usuario(EMAIL, "hash"));
        when(tareas.findByIdAndUsuarioEmail(1L, EMAIL)).thenReturn(Optional.of(tarea));

        service.eliminar(EMAIL, 1L);

        verify(tareas).delete(tarea);
    }
}
