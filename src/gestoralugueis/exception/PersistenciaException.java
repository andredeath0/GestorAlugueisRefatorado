package gestoralugueis.exception;

/**
 * Exceção técnica para falhas na camada de persistência ou conexão com o banco.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
