package gestoralugueis.model.enums;

import gestoralugueis.exception.ValidacaoException;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Estados possíveis de um imóvel no sistema.
 */
public enum StatusImovel {
    DISPONIVEL("Disponivel"),
    OCUPADO("Ocupado"),
    MANUTENCAO("Manutencao");

    private final String valorBanco;

    StatusImovel(String valorBanco) {
        this.valorBanco = valorBanco;
    }

    public String getValorBanco() {
        return valorBanco;
    }

    public static StatusImovel fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("Status do imóvel é obrigatório.");
        }
        String normalizado = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return switch (normalizado) {
            case "DISPONIVEL" -> DISPONIVEL;
            case "OCUPADO", "ALUGADO" -> OCUPADO;
            case "MANUTENCAO" -> MANUTENCAO;
            default -> throw new ValidacaoException("Status do imóvel inválido: " + valor);
        };
    }
}
