package gestoralugueis.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Política padrão: mantém o valor integral sem acréscimos ou descontos.
 */
public class PagamentoEmDiaPolitica implements PoliticaCalculoPagamento {

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase, LocalDate dataVencimento, LocalDate dataPagamento) {
        return valorBase.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return "Pagamento padrão (valor integral)";
    }
}
