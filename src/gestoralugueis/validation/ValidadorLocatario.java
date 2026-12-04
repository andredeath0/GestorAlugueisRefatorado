package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.model.Locatario;

/**
 * Valida os dados cadastrais de um Locatário.
 */
public class ValidadorLocatario implements Validador<Locatario> {

    @Override
    public void validar(Locatario locatario) {
        if (locatario == null) {
            throw new ValidacaoException("Locatário não pode ser nulo.");
        }
        ValidadorUtil.exigirTextoObrigatorio(locatario.getNome(), "Nome");
        locatario.setCpf(ValidadorUtil.exigirCpfValido(locatario.getCpf()));
        ValidadorUtil.exigirTextoObrigatorio(locatario.getTelefone(), "Telefone");
        String telDigitos = ValidadorUtil.limparDigitos(locatario.getTelefone());
        if (telDigitos.length() < 10 || telDigitos.length() > 11) {
            throw new ValidacaoException("Telefone deve conter entre 10 e 11 dígitos.");
        }
        ValidadorUtil.exigirEmailOpcionalValido(locatario.getEmail());
    }
}
