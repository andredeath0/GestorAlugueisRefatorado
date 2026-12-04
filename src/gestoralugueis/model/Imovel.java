package gestoralugueis.model;

import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.enums.StatusImovel;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidade que representa um imóvel disponível para locação em uma vila.
 */
public class Imovel {

    private int idImovel;
    private Vila vila;
    private int numeroApartamento;
    private BigDecimal valorAluguel;
    private StatusImovel status;

    public Imovel(int idImovel, Vila vila, int numeroApartamento, BigDecimal valorAluguel, StatusImovel status) {
        this.idImovel = idImovel;
        this.vila = Objects.requireNonNull(vila, "Vila do imóvel é obrigatória.");
        this.numeroApartamento = numeroApartamento;
        this.valorAluguel = Objects.requireNonNull(valorAluguel, "Valor do aluguel é obrigatório.");
        this.status = Objects.requireNonNull(status, "Status do imóvel é obrigatório.");
    }

    public boolean isDisponivel() {
        return status == StatusImovel.DISPONIVEL;
    }

    /**
     * Marca o imóvel como ocupado caso esteja disponível para locação.
     */
    public void ocupar() {
        if (!isDisponivel()) {
            throw new RegraNegocioException(
                    "Imóvel #" + idImovel + " (Ap. " + numeroApartamento + ") não está disponível. Status atual: " + status);
        }
        this.status = StatusImovel.OCUPADO;
    }

    /**
     * Libera o imóvel para novas locações.
     */
    public void liberar() {
        this.status = StatusImovel.DISPONIVEL;
    }

    public int getIdImovel() {
        return idImovel;
    }

    public void setIdImovel(int idImovel) {
        this.idImovel = idImovel;
    }

    public Vila getVila() {
        return vila;
    }

    public void setVila(Vila vila) {
        this.vila = Objects.requireNonNull(vila, "Vila do imóvel é obrigatória.");
    }

    public int getNumeroApartamento() {
        return numeroApartamento;
    }

    public void setNumeroApartamento(int numeroApartamento) {
        this.numeroApartamento = numeroApartamento;
    }

    public BigDecimal getValorAluguel() {
        return valorAluguel;
    }

    public void setValorAluguel(BigDecimal valorAluguel) {
        this.valorAluguel = Objects.requireNonNull(valorAluguel, "Valor do aluguel é obrigatório.");
    }

    public StatusImovel getStatus() {
        return status;
    }

    public void setStatus(StatusImovel status) {
        this.status = Objects.requireNonNull(status, "Status do imóvel é obrigatório.");
    }

    @Override
    public String toString() {
        return String.format("[%d] Ap. %d | Vila ID: %d (%s) | Valor: R$ %.2f | Status: %s",
                idImovel, numeroApartamento, vila.getIdVila(), vila.getBairro(), valorAluguel, status.getValorBanco());
    }
}
