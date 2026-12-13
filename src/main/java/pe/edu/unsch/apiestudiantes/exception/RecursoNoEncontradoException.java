package pe.edu.unsch.apiestudiantes.exception;

/** Se lanza cuando un recurso solicitado no existe (se responde HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
