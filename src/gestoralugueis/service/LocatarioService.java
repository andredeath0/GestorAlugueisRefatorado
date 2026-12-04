package gestoralugueis.service;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.Locatario;
import gestoralugueis.repository.LocatarioRepository;
import gestoralugueis.validation.Validador;
import gestoralugueis.validation.ValidadorUtil;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Serviço de regras de negócio para CRUD de locatários.
 */
public class LocatarioService {

    private final LocatarioRepository locatarioRepository;
    private final Validador<Locatario> validador;

    public LocatarioService(LocatarioRepository locatarioRepository, Validador<Locatario> validador) {
        this.locatarioRepository = Objects.requireNonNull(locatarioRepository);
        this.validador = Objects.requireNonNull(validador);
    }

    public Locatario cadastrar(Locatario locatario) {
        validador.validar(locatario);
        Optional<Locatario> existente = locatarioRepository.buscarPorCpf(locatario.getCpf());
        if (existente.isPresent()) {
            throw new RegraNegocioException("Já existe locatário cadastrado com o CPF: " + locatario.getCpf());
        }
        return locatarioRepository.salvar(locatario);
    }

    public Locatario buscarPorId(int idLocatario) {
        return locatarioRepository.buscarPorId(idLocatario)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Locatário não encontrado (ID " + idLocatario + ")."));
    }

    public Locatario buscarPorCpf(String cpf) {
        String cpfLimpo = ValidadorUtil.exigirCpfValido(cpf);
        return locatarioRepository.buscarPorCpf(cpfLimpo)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Locatário não encontrado para o CPF: " + cpfLimpo));
    }

    public List<Locatario> listarTodos() {
        return locatarioRepository.listarTodos();
    }

    public Locatario atualizar(Locatario locatario) {
        buscarPorId(locatario.getIdLocatario());
        validador.validar(locatario);
        Optional<Locatario> outroComMesmoCpf = locatarioRepository.buscarPorCpf(locatario.getCpf());
        if (outroComMesmoCpf.isPresent() && outroComMesmoCpf.get().getIdLocatario() != locatario.getIdLocatario()) {
            throw new RegraNegocioException("CPF já pertence a outro locatário: " + locatario.getCpf());
        }
        return locatarioRepository.atualizar(locatario);
    }

    public boolean remover(int idLocatario) {
        buscarPorId(idLocatario);
        return locatarioRepository.remover(idLocatario);
    }
}
