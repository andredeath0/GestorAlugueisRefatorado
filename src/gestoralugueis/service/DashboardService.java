package gestoralugueis.service;

import gestoralugueis.model.Imovel;
import gestoralugueis.model.Pagamento;
import gestoralugueis.model.ResumoDashboard;
import gestoralugueis.model.enums.StatusContrato;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.model.enums.StatusPagamento;
import gestoralugueis.repository.ContratoRepository;
import gestoralugueis.repository.ImovelRepository;
import gestoralugueis.repository.PagamentoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Serviço responsável por consolidar indicadores dinâmicos do painel geral.
 */
public class DashboardService {

    private final ImovelRepository imovelRepository;
    private final ContratoRepository contratoRepository;
    private final PagamentoRepository pagamentoRepository;

    public DashboardService(ImovelRepository imovelRepository, ContratoRepository contratoRepository,
            PagamentoRepository pagamentoRepository) {
        this.imovelRepository = Objects.requireNonNull(imovelRepository);
        this.contratoRepository = Objects.requireNonNull(contratoRepository);
        this.pagamentoRepository = Objects.requireNonNull(pagamentoRepository);
    }

    public ResumoDashboard gerarResumo() {
        List<Pagamento> pagamentos = pagamentoRepository.listarTodos();
        BigDecimal totalArrecadado = pagamentos.stream()
                .filter(p -> p.getStatusPagamento() == StatusPagamento.PAGO)
                .map(Pagamento::getValorPago)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<Pagamento> pendentes = pagamentos.stream()
                .filter(p -> p.getStatusPagamento() == StatusPagamento.PENDENTE
                        || p.getStatusPagamento() == StatusPagamento.ATRASADO)
                .toList();

        BigDecimal valorPendente = pendentes.stream()
                .map(Pagamento::getValorOriginal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<Imovel> imoveis = imovelRepository.listarTodos();
        long totalImoveis = imoveis.size();
        long disponiveis = imoveis.stream().filter(i -> i.getStatus() == StatusImovel.DISPONIVEL).count();
        long ocupados = imoveis.stream().filter(i -> i.getStatus() == StatusImovel.OCUPADO).count();
        long contratosAtivos = contratoRepository.listarPorStatus(StatusContrato.ATIVO).size();

        BigDecimal taxaOcupacao = totalImoveis == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.valueOf(ocupados)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalImoveis), 2, RoundingMode.HALF_UP);

        return new ResumoDashboard(
                totalArrecadado,
                pendentes.size(),
                valorPendente,
                totalImoveis,
                disponiveis,
                ocupados,
                contratosAtivos,
                taxaOcupacao);
    }
}
