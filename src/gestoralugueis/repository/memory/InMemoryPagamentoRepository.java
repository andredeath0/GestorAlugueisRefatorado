package gestoralugueis.repository.memory;

import gestoralugueis.model.Pagamento;
import gestoralugueis.model.enums.StatusPagamento;
import gestoralugueis.repository.PagamentoRepository;
import java.util.List;

/**
 * Repositório em memória para pagamentos.
 */
public class InMemoryPagamentoRepository extends InMemoryBaseRepository<Pagamento> implements PagamentoRepository {

    @Override
    protected int extrairId(Pagamento entidade) {
        return entidade.getIdPagamento();
    }

    @Override
    protected void definirId(Pagamento entidade, int id) {
        entidade.setIdPagamento(id);
    }

    @Override
    public List<Pagamento> listarPorContrato(int idContrato) {
        return armazenamento.values().stream()
                .filter(p -> p.getContrato().getIdContrato() == idContrato)
                .toList();
    }

    @Override
    public List<Pagamento> listarPorStatus(StatusPagamento status) {
        return armazenamento.values().stream()
                .filter(p -> p.getStatusPagamento() == status)
                .toList();
    }
}
