package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.model.Pagamento;
import gestoralugueis.model.enums.StatusPagamento;

/**
 * Valida os dados de um lançamento de Pagamento.
 */
public class ValidadorPagamento implements Validador<Pagamento> {

    @Override
    public void validar(Pagamento pagamento) {
        if (pagamento == null) {
            throw new ValidacaoException("Pagamento não pode ser nulo.");
        }
        if (pagamento.getContrato() == null) {
            throw new ValidacaoException("Contrato do pagamento é obrigatório.");
        }
        if (pagamento.getUsuario() == null) {
            throw new ValidacaoException("Usuário responsável é obrigatório.");
        }
        if (pagamento.getDataVencimento() == null) {
            throw new ValidacaoException("Data de vencimento é obrigatória.");
        }
        ValidadorUtil.exigirValorPositivo(pagamento.getValorOriginal(), "Valor original");
        if (pagamento.getStatusPagamento() == StatusPagamento.PAGO) {
            if (pagamento.getDataPagamento() == null) {
                throw new ValidacaoException("Data do pagamento é obrigatória para pagamentos quitados.");
            }
            ValidadorUtil.exigirValorPositivo(pagamento.getValorPago(), "Valor pago");
        }
    }
}
