package gestoralugueis.repository;

import gestoralugueis.model.Pagamento;
import gestoralugueis.model.enums.StatusPagamento;
import java.util.List;

/**
 * Contrato de persistência para pagamentos.
 */
public interface PagamentoRepository extends CrudRepository<Pagamento, Integer> {

    List<Pagamento> listarPorContrato(int idContrato);

    List<Pagamento> listarPorStatus(StatusPagamento status);
}
