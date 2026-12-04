package gestoralugueis.exception;

/**
 * Exceção lançada quando uma entidade solicitada não existe no repositório.
 */
public class EntidadeNaoEncontradaException extends RegraNegocioException {

    public EntidadeNaoEncontradaException(String message) {
        super(message);
    }
}
