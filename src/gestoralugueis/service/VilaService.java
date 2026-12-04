package gestoralugueis.service;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.model.Vila;
import gestoralugueis.repository.VilaRepository;
import gestoralugueis.validation.Validador;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de regras de negócio para gestão de vilas.
 */
public class VilaService {

    private final VilaRepository vilaRepository;
    private final Validador<Vila> validador;

    public VilaService(VilaRepository vilaRepository, Validador<Vila> validador) {
        this.vilaRepository = Objects.requireNonNull(vilaRepository);
        this.validador = Objects.requireNonNull(validador);
    }

    public Vila cadastrar(Vila vila) {
        validador.validar(vila);
        return vilaRepository.salvar(vila);
    }

    public Vila buscarPorId(int idVila) {
        return vilaRepository.buscarPorId(idVila)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Vila não encontrada (ID " + idVila + ")."));
    }

    public List<Vila> listarTodas() {
        return vilaRepository.listarTodos();
    }

    public Vila atualizar(Vila vila) {
        buscarPorId(vila.getIdVila());
        validador.validar(vila);
        return vilaRepository.atualizar(vila);
    }

    public boolean remover(int idVila) {
        buscarPorId(idVila);
        return vilaRepository.remover(idVila);
    }
}
