package gestoralugueis.repository;

import gestoralugueis.model.Usuario;
import java.util.Optional;

/**
 * Contrato de persistência para usuários.
 */
public interface UsuarioRepository extends CrudRepository<Usuario, Integer> {

    Optional<Usuario> buscarPorLogin(String login);
}
