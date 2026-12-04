package gestoralugueis.repository;

/**
 * Combinação de leitura e escrita para repositórios CRUD completos.
 */
public interface CrudRepository<T, ID> extends LeituraRepository<T, ID>, EscritaRepository<T, ID> {
}
