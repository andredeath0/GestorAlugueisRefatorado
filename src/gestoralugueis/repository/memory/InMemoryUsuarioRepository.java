package gestoralugueis.repository.memory;

import gestoralugueis.model.Usuario;
import gestoralugueis.repository.UsuarioRepository;
import java.util.Optional;

/**
 * Repositório em memória para usuários.
 */
public class InMemoryUsuarioRepository extends InMemoryBaseRepository<Usuario> implements UsuarioRepository {

    @Override
    protected int extrairId(Usuario entidade) {
        return entidade.getIdUsuario();
    }

    @Override
    protected void definirId(Usuario entidade, int id) {
        entidade.setIdUsuario(id);
    }

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        if (login == null) {
            return Optional.empty();
        }
        return armazenamento.values().stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login.trim()))
                .findFirst();
    }
}
