package gestoralugueis.repository;

/**
 * Interface segregada apenas para operações de escrita e remoção (ISP).
 */
public interface EscritaRepository<T, ID> {

    T salvar(T entidade);

    T atualizar(T entidade);

    boolean remover(ID id);
}
