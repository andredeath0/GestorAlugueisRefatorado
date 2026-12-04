package gestoralugueis.repository.memory;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.repository.CrudRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Base compartilhada para repositórios em memória (elimina duplicação de CRUD).
 */
public abstract class InMemoryBaseRepository<T> implements CrudRepository<T, Integer> {

    protected final Map<Integer, T> armazenamento = new LinkedHashMap<>();
    private final AtomicInteger sequencia = new AtomicInteger(1);

    protected abstract int extrairId(T entidade);

    protected abstract void definirId(T entidade, int id);

    @Override
    public T salvar(T entidade) {
        if (extrairId(entidade) <= 0) {
            definirId(entidade, sequencia.getAndIncrement());
        }
        armazenamento.put(extrairId(entidade), entidade);
        return entidade;
    }

    @Override
    public T atualizar(T entidade) {
        int id = extrairId(entidade);
        if (!armazenamento.containsKey(id)) {
            throw new EntidadeNaoEncontradaException("Registro não encontrado para atualização (ID " + id + ").");
        }
        armazenamento.put(id, entidade);
        return entidade;
    }

    @Override
    public boolean remover(Integer id) {
        return armazenamento.remove(id) != null;
    }

    @Override
    public Optional<T> buscarPorId(Integer id) {
        return Optional.ofNullable(armazenamento.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(armazenamento.values());
    }
}
