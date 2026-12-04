package cl.vicente.tareas.excepcion;

public class EmailYaRegistradoException extends RuntimeException {

    public EmailYaRegistradoException(String email) {
        super("Ya existe un usuario con el email " + email);
    }
}
