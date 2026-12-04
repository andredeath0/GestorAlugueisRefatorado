package gestoralugueis.model.enums;

import gestoralugueis.exception.ValidacaoException;
import java.util.Locale;

/**
 * Estados possíveis de um pagamento de aluguel.
 */
public enum StatusPagamento {
    PAGO("Pago"),
    PENDENTE("Pendente"),
    ATRASADO("Atrasado");

    private final String valorBanco;

    StatusPagamento(String valorBanco) {
        this.valorBanco = valorBanco;
    }

    public String getValorBanco() {
        return valorBanco;
    }

    public static StatusPagamento fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("Status do pagamento é obrigatório.");
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        for (StatusPagamento status : values()) {
            if (status.name().equals(normalizado) || status.valorBanco.equalsIgnoreCase(normalizado)) {
                return status;
            }
        }
        throw new ValidacaoException("Status do pagamento inválido: " + valor);
    }
}
