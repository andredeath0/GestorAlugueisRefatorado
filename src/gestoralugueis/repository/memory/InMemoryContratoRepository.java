package gestoralugueis.repository.memory;

import gestoralugueis.model.Contrato;
import gestoralugueis.model.enums.StatusContrato;
import gestoralugueis.repository.ContratoRepository;
import java.util.List;

/**
 * Repositório em memória para contratos.
 */
public class InMemoryContratoRepository extends InMemoryBaseRepository<Contrato> implements ContratoRepository {

    @Override
    protected int extrairId(Contrato entidade) {
        return entidade.getIdContrato();
    }

    @Override
    protected void definirId(Contrato entidade, int id) {
        entidade.setIdContrato(id);
    }

    @Override
    public List<Contrato> listarPorStatus(StatusContrato status) {
        return armazenamento.values().stream()
                .filter(c -> c.getStatusContrato() == status)
                .toList();
    }

    @Override
    public List<Contrato> listarPorLocatario(int idLocatario) {
        return armazenamento.values().stream()
                .filter(c -> c.getLocatario().getIdLocatario() == idLocatario)
                .toList();
    }
}
