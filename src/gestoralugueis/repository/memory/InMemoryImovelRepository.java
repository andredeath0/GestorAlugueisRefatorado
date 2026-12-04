package gestoralugueis.repository.memory;

import gestoralugueis.model.Imovel;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.repository.ImovelRepository;
import java.util.List;

/**
 * Repositório em memória para imóveis.
 */
public class InMemoryImovelRepository extends InMemoryBaseRepository<Imovel> implements ImovelRepository {

    @Override
    protected int extrairId(Imovel entidade) {
        return entidade.getIdImovel();
    }

    @Override
    protected void definirId(Imovel entidade, int id) {
        entidade.setIdImovel(id);
    }

    @Override
    public List<Imovel> listarPorStatus(StatusImovel status) {
        return armazenamento.values().stream()
                .filter(i -> i.getStatus() == status)
                .toList();
    }

    @Override
    public List<Imovel> listarPorVila(int idVila) {
        return armazenamento.values().stream()
                .filter(i -> i.getVila().getIdVila() == idVila)
                .toList();
    }

    @Override
    public boolean existeApartamentoNaVila(int idVila, int numeroApartamento) {
        return armazenamento.values().stream()
                .anyMatch(i -> i.getVila().getIdVila() == idVila
                        && i.getNumeroApartamento() == numeroApartamento);
    }
}
