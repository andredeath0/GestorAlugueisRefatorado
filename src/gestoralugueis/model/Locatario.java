package gestoralugueis.model;

import java.util.Objects;

/**
 * Entidade que representa um locatário (inquilino) no sistema.
 */
public class Locatario {

    private int idLocatario;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;

    public Locatario(int idLocatario, String nome, String cpf, String telefone, String email) {
        this.idLocatario = idLocatario;
        this.nome = Objects.requireNonNull(nome, "Nome do locatário é obrigatório.");
        this.cpf = Objects.requireNonNull(cpf, "CPF do locatário é obrigatório.");
        this.telefone = Objects.requireNonNull(telefone, "Telefone do locatário é obrigatório.");
        this.email = email;
    }

    public int getIdLocatario() {
        return idLocatario;
    }

    public void setIdLocatario(int idLocatario) {
        this.idLocatario = idLocatario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = Objects.requireNonNull(nome, "Nome do locatário é obrigatório.");
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = Objects.requireNonNull(cpf, "CPF do locatário é obrigatório.");
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = Objects.requireNonNull(telefone, "Telefone do locatário é obrigatório.");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | CPF: %s | Tel: %s | Email: %s",
                idLocatario, nome, cpf, telefone, email == null ? "-" : email);
    }
}
