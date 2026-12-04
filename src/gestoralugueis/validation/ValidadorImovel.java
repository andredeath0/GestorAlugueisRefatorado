package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.model.Imovel;

/**
 * Valida os dados cadastrais e financeiros de um Imóvel.
 */
public class ValidadorImovel implements Validador<Imovel> {

    @Override
    public void validar(Imovel imovel) {
        if (imovel == null) {
            throw new ValidacaoException("Imóvel não pode ser nulo.");
        }
        if (imovel.getVila() == null || imovel.getVila().getIdVila() <= 0) {
            throw new ValidacaoException("Imóvel deve estar vinculado a uma vila válida.");
        }
        if (imovel.getNumeroApartamento() <= 0) {
            throw new ValidacaoException("Número do apartamento deve ser maior que zero.");
        }
        ValidadorUtil.exigirValorPositivo(imovel.getValorAluguel(), "Valor do aluguel");
    }
}
