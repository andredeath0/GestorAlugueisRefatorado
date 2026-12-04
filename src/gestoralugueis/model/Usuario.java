package gestoralugueis.model;

import gestoralugueis.model.enums.PerfilUsuario;
import java.util.Objects;

/**
 * Entidade que representa um usuário operador do sistema.
 */
public class Usuario {

    private int idUsuario;
    private String nome;
    private String login;
    private String senhaHash;
    private PerfilUsuario perfil;

    public Usuario(int idUsuario, String nome, String login, String senhaHash, PerfilUsuario perfil) {
        this.idUsuario = idUsuario;
        this.nome = Objects.requireNonNull(nome, "Nome do usuário é obrigatório.");
        this.login = Objects.requireNonNull(login, "Login do usuário é obrigatório.");
        this.senhaHash = Objects.requireNonNull(senhaHash, "Hash da senha é obrigatório.");
        this.perfil = Objects.requireNonNull(perfil, "Perfil do usuário é obrigatório.");
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = Objects.requireNonNull(nome, "Nome do usuário é obrigatório.");
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = Objects.requireNonNull(login, "Login do usuário é obrigatório.");
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = Objects.requireNonNull(senhaHash, "Hash da senha é obrigatório.");
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = Objects.requireNonNull(perfil, "Perfil do usuário é obrigatório.");
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - Perfil: %s", idUsuario, nome, login, perfil);
    }
}
