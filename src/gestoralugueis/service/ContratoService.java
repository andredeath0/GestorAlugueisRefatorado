package gestoralugueis.service;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.Contrato;
import gestoralugueis.model.Imovel;
import gestoralugueis.model.Locatario;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.enums.StatusContrato;
import gestoralugueis.repository.ContratoRepository;
import gestoralugueis.repository.ImovelRepository;
import gestoralugueis.repository.LocatarioRepository;
import gestoralugueis.repository.UsuarioRepository;
import gestoralugueis.validation.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Serviço responsável pelo ciclo de vida dos contratos de locação.
 */
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ImovelRepository imovelRepository;
    private final LocatarioRepository locatarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final Validador<Contrato> validador;

    public ContratoService(ContratoRepository contratoRepository, ImovelRepository imovelRepository,
            LocatarioRepository locatarioRepository, UsuarioRepository usuarioRepository,
            Validador<Contrato> validador) {
        this.contratoRepository = Objects.requireNonNull(contratoRepository);
        this.imovelRepository = Objects.requireNonNull(imovelRepository);
        this.locatarioRepository = Objects.requireNonNull(locatarioRepository);
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.validador = Objects.requireNonNull(validador);
    }

    public Contrato registrarContrato(int idImovel, int idLocatario, int idUsuario,
            LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMensal) {
        Imovel imovel = imovelRepository.buscarPorId(idImovel)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Imóvel não encontrado (ID " + idImovel + ")."));
        Locatario locatario = locatarioRepository.buscarPorId(idLocatario)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Locatário não encontrado (ID " + idLocatario + ")."));
        Usuario usuario = usuarioRepository.buscarPorId(idUsuario)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado (ID " + idUsuario + ")."));

        if (!imovel.isDisponivel()) {
            throw new RegraNegocioException(
                    "Imóvel #" + idImovel + " não está disponível para novo contrato.");
        }

        BigDecimal valorFinal = valorMensal != null ? valorMensal : imovel.getValorAluguel();
        Contrato contrato = new Contrato(0, imovel, locatario, usuario,
                dataInicio, dataFim, valorFinal, StatusContrato.ATIVO);
        validador.validar(contrato);

        imovel.ocupar();
        imovelRepository.atualizar(imovel);
        return contratoRepository.salvar(contrato);
    }

    public Contrato encerrarContrato(int idContrato) {
        Contrato contrato = buscarPorId(idContrato);
        contrato.encerrar();

        Imovel imovel = contrato.getImovel();
        imovel.liberar();
        imovelRepository.atualizar(imovel);
        return contratoRepository.atualizar(contrato);
    }

    public Contrato buscarPorId(int idContrato) {
        return contratoRepository.buscarPorId(idContrato)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Contrato não encontrado (ID " + idContrato + ")."));
    }

    public List<Contrato> listarAtivos() {
        return contratoRepository.listarPorStatus(StatusContrato.ATIVO);
    }

    public List<Contrato> listarTodos() {
        return contratoRepository.listarTodos();
    }
}
