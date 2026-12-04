package gestoralugueis.exception;

/**
 * Exceção lançada quando credenciais ou permissões de acesso são inválidas.
 */
public class AutenticacaoException extends RegraNegocioException {

    public AutenticacaoException(String message) {
        super(message);
    }
}
