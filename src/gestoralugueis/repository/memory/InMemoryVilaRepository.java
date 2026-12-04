package gestoralugueis.repository.memory;

import gestoralugueis.model.Vila;
import gestoralugueis.repository.VilaRepository;

/**
 * Repositório em memória para vilas.
 */
public class InMemoryVilaRepository extends InMemoryBaseRepository<Vila> implements VilaRepository {

    @Override
    protected int extrairId(Vila entidade) {
        return entidade.getIdVila();
    }

    @Override
    protected void definirId(Vila entidade, int id) {
        entidade.setIdVila(id);
    }
}
