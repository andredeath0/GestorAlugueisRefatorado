package gestoralugueis.model;

import java.util.Objects;

/**
 * Entidade que representa uma vila/condomínio de imóveis.
 */
public class Vila {

    private int idVila;
    private String endereco;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;

    public Vila(int idVila, String endereco, String bairro, String cidade, String estado, String cep) {
        this.idVila = idVila;
        this.endereco = Objects.requireNonNull(endereco, "Endereço da vila é obrigatório.");
        this.bairro = Objects.requireNonNull(bairro, "Bairro da vila é obrigatório.");
        this.cidade = Objects.requireNonNull(cidade, "Cidade da vila é obrigatória.");
        this.estado = Objects.requireNonNull(estado, "Estado da vila é obrigatório.");
        this.cep = Objects.requireNonNull(cep, "CEP da vila é obrigatório.");
    }

    public int getIdVila() {
        return idVila;
    }

    public void setIdVila(int idVila) {
        this.idVila = idVila;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = Objects.requireNonNull(endereco, "Endereço da vila é obrigatório.");
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = Objects.requireNonNull(bairro, "Bairro da vila é obrigatório.");
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = Objects.requireNonNull(cidade, "Cidade da vila é obrigatória.");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = Objects.requireNonNull(estado, "Estado da vila é obrigatório.");
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = Objects.requireNonNull(cep, "CEP da vila é obrigatório.");
    }

    @Override
    public String toString() {
        return String.format("[%d] Vila - %s, %s - %s/%s (CEP: %s)",
                idVila, endereco, bairro, cidade, estado, cep);
    }
}
