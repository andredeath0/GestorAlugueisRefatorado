package gestoralugueis.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Política promocional: aplica desconto para pagamentos efetuados até a data de vencimento.
 */
public class PagamentoComDescontoPontualidadePolitica implements PoliticaCalculoPagamento {

    private final BigDecimal percentualDesconto;

    public PagamentoComDescontoPontualidadePolitica() {
        this(new BigDecimal("0.05"));
    }

    public PagamentoComDescontoPontualidadePolitica(BigDecimal percentualDesconto) {
        this.percentualDesconto = percentualDesconto;
    }

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase, LocalDate dataVencimento, LocalDate dataPagamento) {
        if (dataVencimento != null && dataPagamento != null && !dataPagamento.isAfter(dataVencimento)) {
            BigDecimal desconto = valorBase.multiply(percentualDesconto);
            return valorBase.subtract(desconto).setScale(2, RoundingMode.HALF_UP);
        }
        return valorBase.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return "Pagamento com desconto por pontualidade";
    }
}
