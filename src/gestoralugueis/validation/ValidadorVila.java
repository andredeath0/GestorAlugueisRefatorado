package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.model.Vila;

/**
 * Valida os dados cadastrais de uma Vila.
 */
public class ValidadorVila implements Validador<Vila> {

    @Override
    public void validar(Vila vila) {
        if (vila == null) {
            throw new ValidacaoException("Vila não pode ser nula.");
        }
        ValidadorUtil.exigirTextoObrigatorio(vila.getEndereco(), "Endereço");
        ValidadorUtil.exigirTextoObrigatorio(vila.getBairro(), "Bairro");
        ValidadorUtil.exigirTextoObrigatorio(vila.getCidade(), "Cidade");
        vila.setEstado(ValidadorUtil.exigirEstadoValido(vila.getEstado()));
        vila.setCep(ValidadorUtil.exigirCepValido(vila.getCep()));
    }
}
