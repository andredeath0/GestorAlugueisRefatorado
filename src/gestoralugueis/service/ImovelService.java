package gestoralugueis.service;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.Imovel;
import gestoralugueis.model.Vila;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.repository.ImovelRepository;
import gestoralugueis.repository.VilaRepository;
import gestoralugueis.validation.Validador;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de regras de negócio para gestão de imóveis.
 */
public class ImovelService {

    private final ImovelRepository imovelRepository;
    private final VilaRepository vilaRepository;
    private final Validador<Imovel> validador;

    public ImovelService(ImovelRepository imovelRepository, VilaRepository vilaRepository, Validador<Imovel> validador) {
        this.imovelRepository = Objects.requireNonNull(imovelRepository);
        this.vilaRepository = Objects.requireNonNull(vilaRepository);
        this.validador = Objects.requireNonNull(validador);
    }

    public Imovel cadastrar(int idVila, int numeroApartamento, BigDecimal valorAluguel) {
        Vila vila = vilaRepository.buscarPorId(idVila)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Vila não encontrada (ID " + idVila + ")."));

        if (imovelRepository.existeApartamentoNaVila(idVila, numeroApartamento)) {
            throw new RegraNegocioException(
                    "Apartamento " + numeroApartamento + " já está cadastrado na vila #" + idVila + ".");
        }

        Imovel imovel = new Imovel(0, vila, numeroApartamento, valorAluguel, StatusImovel.DISPONIVEL);
        validador.validar(imovel);
        return imovelRepository.salvar(imovel);
    }

    public Imovel buscarPorId(int idImovel) {
        return imovelRepository.buscarPorId(idImovel)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Imóvel não encontrado (ID " + idImovel + ")."));
    }

    public List<Imovel> listarTodos() {
        return imovelRepository.listarTodos();
    }

    public List<Imovel> listarDisponiveis() {
        return imovelRepository.listarPorStatus(StatusImovel.DISPONIVEL);
    }

    public Imovel atualizarStatus(int idImovel, StatusImovel novoStatus) {
        Imovel imovel = buscarPorId(idImovel);
        imovel.setStatus(Objects.requireNonNull(novoStatus, "Novo status é obrigatório."));
        return imovelRepository.atualizar(imovel);
    }
}
