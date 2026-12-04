package gestoralugueis.exception;

/**
 * Exceção lançada quando dados de entrada violam regras de validação.
 */
public class ValidacaoException extends RegraNegocioException {

    public ValidacaoException(String message) {
        super(message);
    }
}
