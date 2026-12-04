package gestoralugueis.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * DTO imutável com indicadores consolidados para o painel de gestão (Desktop ou Web).
 */
public class ResumoDashboard {

    private final BigDecimal totalArrecadado;
    private final long totalPendencias;
    private final BigDecimal valorPendente;
    private final long totalImoveis;
    private final long imoveisDisponiveis;
    private final long imoveisOcupados;
    private final long contratosAtivos;
    private final BigDecimal taxaOcupacaoPercentual;

    public ResumoDashboard(BigDecimal totalArrecadado, long totalPendencias, BigDecimal valorPendente,
            long totalImoveis, long imoveisDisponiveis, long imoveisOcupados,
            long contratosAtivos, BigDecimal taxaOcupacaoPercentual) {
        this.totalArrecadado = Objects.requireNonNull(totalArrecadado);
        this.totalPendencias = totalPendencias;
        this.valorPendente = Objects.requireNonNull(valorPendente);
        this.totalImoveis = totalImoveis;
        this.imoveisDisponiveis = imoveisDisponiveis;
        this.imoveisOcupados = imoveisOcupados;
        this.contratosAtivos = contratosAtivos;
        this.taxaOcupacaoPercentual = Objects.requireNonNull(taxaOcupacaoPercentual);
    }

    public BigDecimal getTotalArrecadado() {
        return totalArrecadado;
    }

    public long getTotalPendencias() {
        return totalPendencias;
    }

    public BigDecimal getValorPendente() {
        return valorPendente;
    }

    public long getTotalImoveis() {
        return totalImoveis;
    }

    public long getImoveisDisponiveis() {
        return imoveisDisponiveis;
    }

    public long getImoveisOcupados() {
        return imoveisOcupados;
    }

    public long getContratosAtivos() {
        return contratosAtivos;
    }

    public BigDecimal getTaxaOcupacaoPercentual() {
        return taxaOcupacaoPercentual;
    }

    @Override
    public String toString() {
        return String.format(
                "ResumoDashboard[arrecadado=R$ %.2f, pendencias=%d (R$ %.2f), imoveis=%d (disp=%d, ocup=%d), contratosAtivos=%d, ocupacao=%.2f%%]",
                totalArrecadado, totalPendencias, valorPendente, totalImoveis,
                imoveisDisponiveis, imoveisOcupados, contratosAtivos, taxaOcupacaoPercentual);
    }
}
