package gestoralugueis.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Política de cálculo com multa fixa e juros diários para pagamentos após o vencimento.
 */
public class PagamentoComMultaAtrasoPolitica implements PoliticaCalculoPagamento {

    private final BigDecimal percentualMulta;
    private final BigDecimal percentualJurosDia;

    public PagamentoComMultaAtrasoPolitica() {
        this(new BigDecimal("0.02"), new BigDecimal("0.00033"));
    }

    public PagamentoComMultaAtrasoPolitica(BigDecimal percentualMulta, BigDecimal percentualJurosDia) {
        this.percentualMulta = percentualMulta;
        this.percentualJurosDia = percentualJurosDia;
    }

    @Override
    public BigDecimal calcularValorFinal(BigDecimal valorBase, LocalDate dataVencimento, LocalDate dataPagamento) {
        if (dataVencimento == null || dataPagamento == null || !dataPagamento.isAfter(dataVencimento)) {
            return valorBase.setScale(2, RoundingMode.HALF_UP);
        }
        long diasAtraso = ChronoUnit.DAYS.between(dataVencimento, dataPagamento);
        BigDecimal multa = valorBase.multiply(percentualMulta);
        BigDecimal juros = valorBase.multiply(percentualJurosDia).multiply(BigDecimal.valueOf(diasAtraso));
        return valorBase.add(multa).add(juros).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return "Pagamento com multa e juros por atraso";
    }
}
