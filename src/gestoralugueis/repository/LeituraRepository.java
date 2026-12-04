package gestoralugueis.repository;

import java.util.List;
import java.util.Optional;

/**
 * Interface segregada apenas para operações de leitura (ISP).
 */
public interface LeituraRepository<T, ID> {

    Optional<T> buscarPorId(ID id);

    List<T> listarTodos();
}
