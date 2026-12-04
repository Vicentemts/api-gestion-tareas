package cl.vicente.tareas.servicio;

import cl.vicente.tareas.dto.LoginRequest;
import cl.vicente.tareas.dto.RegistroRequest;
import cl.vicente.tareas.dto.TokenResponse;
import cl.vicente.tareas.excepcion.CredencialesInvalidasException;
import cl.vicente.tareas.excepcion.EmailYaRegistradoException;
import cl.vicente.tareas.modelo.Usuario;
import cl.vicente.tareas.repositorio.UsuarioRepository;
import cl.vicente.tareas.seguridad.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public TokenResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new EmailYaRegistradoException(email);
        }
        usuarios.save(new Usuario(email, encoder.encode(request.password())));
        return TokenResponse.bearer(jwtService.generarToken(email));
    }

    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Usuario usuario = usuarios.findByEmail(email)
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);
        return TokenResponse.bearer(jwtService.generarToken(usuario.getEmail()));
    }
}
