package gestoralugueis.model.enums;

import gestoralugueis.exception.ValidacaoException;
import java.util.Locale;

/**
 * Estados possíveis de um contrato de locação.
 */
public enum StatusContrato {
    ATIVO("Ativo"),
    ENCERRADO("Encerrado"),
    CANCELADO("Cancelado");

    private final String valorBanco;

    StatusContrato(String valorBanco) {
        this.valorBanco = valorBanco;
    }

    public String getValorBanco() {
        return valorBanco;
    }

    public static StatusContrato fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("Status do contrato é obrigatório.");
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        for (StatusContrato status : values()) {
            if (status.name().equals(normalizado) || status.valorBanco.equalsIgnoreCase(normalizado)) {
                return status;
            }
        }
        throw new ValidacaoException("Status do contrato inválido: " + valor);
    }
}
