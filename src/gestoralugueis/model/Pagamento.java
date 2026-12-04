package gestoralugueis.model;

import gestoralugueis.model.enums.StatusPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidade que representa um lançamento de pagamento vinculado a um contrato.
 */
public class Pagamento {

    private int idPagamento;
    private Contrato contrato;
    private Usuario usuario;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private BigDecimal valorOriginal;
    private BigDecimal valorPago;
    private StatusPagamento statusPagamento;

    public Pagamento(int idPagamento, Contrato contrato, Usuario usuario, LocalDate dataVencimento,
            LocalDate dataPagamento, BigDecimal valorOriginal, BigDecimal valorPago, StatusPagamento statusPagamento) {
        this.idPagamento = idPagamento;
        this.contrato = Objects.requireNonNull(contrato, "Contrato do pagamento é obrigatório.");
        this.usuario = Objects.requireNonNull(usuario, "Usuário responsável é obrigatório.");
        this.dataVencimento = Objects.requireNonNull(dataVencimento, "Data de vencimento é obrigatória.");
        this.dataPagamento = dataPagamento;
        this.valorOriginal = Objects.requireNonNull(valorOriginal, "Valor original é obrigatório.");
        this.valorPago = Objects.requireNonNull(valorPago, "Valor pago é obrigatório.");
        this.statusPagamento = Objects.requireNonNull(statusPagamento, "Status do pagamento é obrigatório.");
    }

    public int getIdPagamento() {
        return idPagamento;
    }

    public void setIdPagamento(int idPagamento) {
        this.idPagamento = idPagamento;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public void setContrato(Contrato contrato) {
        this.contrato = Objects.requireNonNull(contrato, "Contrato do pagamento é obrigatório.");
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = Objects.requireNonNull(usuario, "Usuário responsável é obrigatório.");
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = Objects.requireNonNull(dataVencimento, "Data de vencimento é obrigatória.");
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public BigDecimal getValorOriginal() {
        return valorOriginal;
    }

    public void setValorOriginal(BigDecimal valorOriginal) {
        this.valorOriginal = Objects.requireNonNull(valorOriginal, "Valor original é obrigatório.");
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = Objects.requireNonNull(valorPago, "Valor pago é obrigatório.");
    }

    public StatusPagamento getStatusPagamento() {
        return statusPagamento;
    }

    public void setStatusPagamento(StatusPagamento statusPagamento) {
        this.statusPagamento = Objects.requireNonNull(statusPagamento, "Status do pagamento é obrigatório.");
    }

    @Override
    public String toString() {
        return String.format("Pagamento #%d | Contrato #%d | Venc: %s | Pgto: %s | Valor: R$ %.2f | Status: %s",
                idPagamento, contrato.getIdContrato(), dataVencimento,
                dataPagamento == null ? "-" : dataPagamento.toString(),
                valorPago, statusPagamento.getValorBanco());
    }
}
