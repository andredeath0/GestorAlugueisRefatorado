package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.model.Contrato;

/**
 * Valida a consistência de um Contrato de locação.
 */
public class ValidadorContrato implements Validador<Contrato> {

    @Override
    public void validar(Contrato contrato) {
        if (contrato == null) {
            throw new ValidacaoException("Contrato não pode ser nulo.");
        }
        if (contrato.getImovel() == null) {
            throw new ValidacaoException("Imóvel do contrato é obrigatório.");
        }
        if (contrato.getLocatario() == null) {
            throw new ValidacaoException("Locatário do contrato é obrigatório.");
        }
        if (contrato.getUsuario() == null) {
            throw new ValidacaoException("Usuário responsável pelo contrato é obrigatório.");
        }
        if (contrato.getDataInicio() == null || contrato.getDataFim() == null) {
            throw new ValidacaoException("Datas de início e término do contrato são obrigatórias.");
        }
        if (contrato.getDataFim().isBefore(contrato.getDataInicio())) {
            throw new ValidacaoException("Data de término não pode ser anterior à data de início.");
        }
        ValidadorUtil.exigirValorPositivo(contrato.getValorMensal(), "Valor mensal");
    }
}
