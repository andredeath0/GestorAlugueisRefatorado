package gestoralugueis.service;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.Contrato;
import gestoralugueis.model.Pagamento;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.enums.StatusPagamento;
import gestoralugueis.repository.ContratoRepository;
import gestoralugueis.repository.PagamentoRepository;
import gestoralugueis.repository.UsuarioRepository;
import gestoralugueis.strategy.PoliticaCalculoPagamento;
import gestoralugueis.validation.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Serviço responsável pelo registro e consulta de pagamentos usando Strategy (OCP).
 */
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ContratoRepository contratoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Validador<Pagamento> validador;

    public PagamentoService(PagamentoRepository pagamentoRepository, ContratoRepository contratoRepository,
            UsuarioRepository usuarioRepository, Validador<Pagamento> validador) {
        this.pagamentoRepository = Objects.requireNonNull(pagamentoRepository);
        this.contratoRepository = Objects.requireNonNull(contratoRepository);
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.validador = Objects.requireNonNull(validador);
    }

    public Pagamento registrarPagamento(int idContrato, int idUsuario, LocalDate dataVencimento,
            LocalDate dataPagamento, PoliticaCalculoPagamento politica) {
        Objects.requireNonNull(politica, "Política de cálculo de pagamento é obrigatória.");

        Contrato contrato = buscarContrato(idContrato);
        if (!contrato.isAtivo()) {
            throw new RegraNegocioException(
                    "Não é possível registrar pagamento para contrato não ativo (ID " + idContrato + ").");
        }
        Usuario usuario = buscarUsuario(idUsuario);

        BigDecimal valorOriginal = contrato.getValorMensal();
        BigDecimal valorFinal = politica.calcularValorFinal(valorOriginal, dataVencimento, dataPagamento);

        Pagamento pagamento = new Pagamento(0, contrato, usuario, dataVencimento,
                dataPagamento, valorOriginal, valorFinal, StatusPagamento.PAGO);
        validador.validar(pagamento);
        return pagamentoRepository.salvar(pagamento);
    }

    public Pagamento registrarPendencia(int idContrato, int idUsuario, LocalDate dataVencimento,
            StatusPagamento status) {
        if (status != StatusPagamento.PENDENTE && status != StatusPagamento.ATRASADO) {
            throw new RegraNegocioException("Status de pendência deve ser PENDENTE ou ATRASADO.");
        }
        Contrato contrato = buscarContrato(idContrato);
        Usuario usuario = buscarUsuario(idUsuario);

        BigDecimal valorOriginal = contrato.getValorMensal();
        Pagamento pagamento = new Pagamento(0, contrato, usuario, dataVencimento,
                null, valorOriginal, valorOriginal, status);
        validador.validar(pagamento);
        return pagamentoRepository.salvar(pagamento);
    }

    public List<Pagamento> listarPorContrato(int idContrato) {
        return pagamentoRepository.listarPorContrato(idContrato);
    }

    public List<Pagamento> listarTodos() {
        return pagamentoRepository.listarTodos();
    }

    private Contrato buscarContrato(int idContrato) {
        return contratoRepository.buscarPorId(idContrato)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Contrato não encontrado (ID " + idContrato + ")."));
    }

    private Usuario buscarUsuario(int idUsuario) {
        return usuarioRepository.buscarPorId(idUsuario)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado (ID " + idUsuario + ")."));
    }
}
