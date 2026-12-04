package gestoralugueis.repository;

import gestoralugueis.model.Locatario;
import java.util.Optional;

/**
 * Contrato de persistência para locatários.
 */
public interface LocatarioRepository extends CrudRepository<Locatario, Integer> {

    Optional<Locatario> buscarPorCpf(String cpf);
}
