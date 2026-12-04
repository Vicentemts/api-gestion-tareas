package cl.vicente.tareas;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Prueba de integración: levanta toda la app (con H2) y llama a la API como un cliente real. */
@SpringBootTest
@AutoConfigureMockMvc
class TareaApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String token;

    @BeforeEach
    void registrarUsuario() throws Exception {
        token = registrar("usuario-" + UUID.randomUUID() + "@correo.cl");
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/tareas")).andExpect(status().isUnauthorized());
    }

    @Test
    void registroConEmailRepetidoDevuelve409() throws Exception {
        String email = "repetido-" + UUID.randomUUID() + "@correo.cl";
        registrar(email);

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("email", email, "password", "clave12345"))))
                .andExpect(status().isConflict());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        String email = "login-" + UUID.randomUUID() + "@correo.cl";
        registrar(email);

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("email", email, "password", "incorrecta"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", is("Email o contraseña incorrectos")));
    }

    @Test
    void crearTareaSinTituloDevuelve400ConDetalle() throws Exception {
        mvc.perform(post("/api/tareas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("descripcion", "sin título"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles[0]").value("titulo: El título es obligatorio"));
    }

    @Test
    void flujoCompletoCrearListarActualizarYEliminar() throws Exception {
        // Crear
        String respuesta = mvc.perform(post("/api/tareas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("titulo", "Estudiar Spring", "fechaLimite", "2030-01-31"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado", is("PENDIENTE")))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();

        // Listar
        mvc.perform(get("/api/tareas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Actualizar
        mvc.perform(put("/api/tareas/" + id).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("titulo", "Estudiar Spring Security", "estado", "COMPLETADA"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("COMPLETADA")));

        // Filtrar por estado
        mvc.perform(get("/api/tareas?estado=PENDIENTE").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$", hasSize(0)));

        // Eliminar
        mvc.perform(delete("/api/tareas/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/tareas/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void unUsuarioNoPuedeVerLasTareasDeOtro() throws Exception {
        String respuesta = mvc.perform(post("/api/tareas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("titulo", "Privada"))))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();

        String otroToken = registrar("otro-" + UUID.randomUUID() + "@correo.cl");

        mvc.perform(get("/api/tareas/" + id).header("Authorization", "Bearer " + otroToken))
                .andExpect(status().isNotFound());
    }

    private String registrar(String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo(Map.of("email", email, "password", "clave12345"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return nodo.get("token").asText();
    }

    private String cuerpo(Map<String, ?> datos) throws Exception {
        return json.writeValueAsString(datos);
    }
}
