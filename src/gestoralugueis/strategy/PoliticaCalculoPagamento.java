package gestoralugueis.strategy;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Estratégia de cálculo do valor final de pagamento (OCP / Padrão Strategy).
 */
public interface PoliticaCalculoPagamento {

    BigDecimal calcularValorFinal(BigDecimal valorBase, LocalDate dataVencimento, LocalDate dataPagamento);

    String getDescricao();
}
