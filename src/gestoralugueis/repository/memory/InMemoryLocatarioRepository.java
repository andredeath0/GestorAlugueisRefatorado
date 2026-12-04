package gestoralugueis.repository.memory;

import gestoralugueis.model.Locatario;
import gestoralugueis.repository.LocatarioRepository;
import java.util.Optional;

/**
 * Repositório em memória para locatários.
 */
public class InMemoryLocatarioRepository extends InMemoryBaseRepository<Locatario> implements LocatarioRepository {

    @Override
    protected int extrairId(Locatario entidade) {
        return entidade.getIdLocatario();
    }

    @Override
    protected void definirId(Locatario entidade, int id) {
        entidade.setIdLocatario(id);
    }

    @Override
    public Optional<Locatario> buscarPorCpf(String cpf) {
        if (cpf == null) {
            return Optional.empty();
        }
        return armazenamento.values().stream()
                .filter(l -> l.getCpf().equals(cpf))
                .findFirst();
    }
}
