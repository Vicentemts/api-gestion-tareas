package cl.vicente.tareas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.vicente.tareas.seguridad.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "un-secreto-de-prueba-bastante-largo-para-hmac-256";

    private final JwtService jwtService = new JwtService(SECRETO, 60);

    @Test
    void generaUnTokenDeDondeSePuedeLeerElEmail() {
        String token = jwtService.generarToken("vicente@correo.cl");

        assertThat(jwtService.obtenerEmail(token)).isEqualTo("vicente@correo.cl");
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        JwtService otro = new JwtService("otra-clave-distinta-tambien-muy-larga-para-hmac-256", 60);
        String token = otro.generarToken("vicente@correo.cl");

        assertThatThrownBy(() -> jwtService.obtenerEmail(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnTokenExpirado() {
        JwtService expirado = new JwtService(SECRETO, -1);
        String token = expirado.generarToken("vicente@correo.cl");

        assertThatThrownBy(() -> jwtService.obtenerEmail(token)).isInstanceOf(JwtException.class);
    }
}
