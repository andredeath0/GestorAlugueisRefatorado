package gestoralugueis.validation;

import gestoralugueis.exception.ValidacaoException;
import java.math.BigDecimal;

/**
 * Utilitários compartilhados para validação de campos de domínio.
 */
public final class ValidadorUtil {

    private ValidadorUtil() {
    }

    public static void exigirTextoObrigatorio(String valor, String nomeCampo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' é obrigatório.");
        }
    }

    public static String limparDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static String exigirCpfValido(String cpf) {
        exigirTextoObrigatorio(cpf, "CPF");
        String digitos = limparDigitos(cpf);
        if (digitos.length() != 11) {
            throw new ValidacaoException("CPF deve conter exatamente 11 dígitos numéricos.");
        }
        return digitos;
    }

    public static String exigirCepValido(String cep) {
        exigirTextoObrigatorio(cep, "CEP");
        String digitos = limparDigitos(cep);
        if (digitos.length() != 8) {
            throw new ValidacaoException("CEP deve conter exatamente 8 dígitos numéricos.");
        }
        return digitos;
    }

    public static String exigirEstadoValido(String estado) {
        exigirTextoObrigatorio(estado, "Estado (UF)");
        String uf = estado.trim().toUpperCase();
        if (!uf.matches("[A-Z]{2}")) {
            throw new ValidacaoException("Estado (UF) deve conter exatamente 2 letras.");
        }
        return uf;
    }

    public static void exigirEmailOpcionalValido(String email) {
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new ValidacaoException("E-mail informado é inválido: " + email);
        }
    }

    public static void exigirValorPositivo(BigDecimal valor, String nomeCampo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' deve ser maior que zero.");
        }
    }
}
