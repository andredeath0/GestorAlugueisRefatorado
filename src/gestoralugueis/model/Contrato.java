package gestoralugueis.model;

import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.enums.StatusContrato;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidade que representa um contrato de locação entre locatário e imóvel.
 */
public class Contrato {

    private int idContrato;
    private Imovel imovel;
    private Locatario locatario;
    private Usuario usuario;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private BigDecimal valorMensal;
    private StatusContrato statusContrato;

    public Contrato(int idContrato, Imovel imovel, Locatario locatario, Usuario usuario,
            LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMensal, StatusContrato statusContrato) {
        this.idContrato = idContrato;
        this.imovel = Objects.requireNonNull(imovel, "Imóvel do contrato é obrigatório.");
        this.locatario = Objects.requireNonNull(locatario, "Locatário do contrato é obrigatório.");
        this.usuario = Objects.requireNonNull(usuario, "Usuário responsável é obrigatório.");
        this.dataInicio = Objects.requireNonNull(dataInicio, "Data de início é obrigatória.");
        this.dataFim = Objects.requireNonNull(dataFim, "Data de término é obrigatória.");
        this.valorMensal = Objects.requireNonNull(valorMensal, "Valor mensal é obrigatório.");
        this.statusContrato = Objects.requireNonNull(statusContrato, "Status do contrato é obrigatório.");
    }

    public boolean isAtivo() {
        return statusContrato == StatusContrato.ATIVO;
    }

    /**
     * Encerra um contrato ativo. A transição do imóvel é coordenada pelo serviço de contratos.
     */
    public void encerrar() {
        if (!isAtivo()) {
            throw new RegraNegocioException(
                    "Contrato #" + idContrato + " não pode ser encerrado pois está com status: " + statusContrato);
        }
        this.statusContrato = StatusContrato.ENCERRADO;
    }

    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        this.idContrato = idContrato;
    }

    public Imovel getImovel() {
        return imovel;
    }

    public void setImovel(Imovel imovel) {
        this.imovel = Objects.requireNonNull(imovel, "Imóvel do contrato é obrigatório.");
    }

    public Locatario getLocatario() {
        return locatario;
    }

    public void setLocatario(Locatario locatario) {
        this.locatario = Objects.requireNonNull(locatario, "Locatário do contrato é obrigatório.");
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = Objects.requireNonNull(usuario, "Usuário responsável é obrigatório.");
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = Objects.requireNonNull(dataInicio, "Data de início é obrigatória.");
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = Objects.requireNonNull(dataFim, "Data de término é obrigatória.");
    }

    public BigDecimal getValorMensal() {
        return valorMensal;
    }

    public void setValorMensal(BigDecimal valorMensal) {
        this.valorMensal = Objects.requireNonNull(valorMensal, "Valor mensal é obrigatório.");
    }

    public StatusContrato getStatusContrato() {
        return statusContrato;
    }

    public void setStatusContrato(StatusContrato statusContrato) {
        this.statusContrato = Objects.requireNonNull(statusContrato, "Status do contrato é obrigatório.");
    }

    @Override
    public String toString() {
        return String.format("Contrato #%d | Ap. %d | Inquilino: %s | Valor: R$ %.2f | Status: %s | Op: %s",
                idContrato, imovel.getNumeroApartamento(), locatario.getNome(),
                valorMensal, statusContrato.getValorBanco(), usuario.getNome());
    }
}
