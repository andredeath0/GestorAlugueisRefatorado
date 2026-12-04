package gestoralugueis.model.enums;

import gestoralugueis.exception.ValidacaoException;
import java.util.Locale;

/**
 * Perfis de acesso suportados pelo sistema.
 */
public enum PerfilUsuario {
    ADMIN("ADMIN"),
    FUNCIONARIO("FUNCIONARIO");

    private final String valorBanco;

    PerfilUsuario(String valorBanco) {
        this.valorBanco = valorBanco;
    }

    public String getValorBanco() {
        return valorBanco;
    }

    public static PerfilUsuario fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("Perfil de usuário é obrigatório.");
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        for (PerfilUsuario perfil : values()) {
            if (perfil.name().equals(normalizado) || perfil.valorBanco.equalsIgnoreCase(normalizado)) {
                return perfil;
            }
        }
        throw new ValidacaoException("Perfil de usuário inválido: " + valor);
    }
}
