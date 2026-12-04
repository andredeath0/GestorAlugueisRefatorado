package gestoralugueis.infrastructure;

import java.util.Objects;

/**
 * Configuração de conexão com banco de dados sem credenciais fixas no código.
 */
public class ConfiguracaoBanco {

    private final String url;
    private final String usuario;
    private final String senha;

    public ConfiguracaoBanco(String url, String usuario, String senha) {
        this.url = Objects.requireNonNull(url, "URL do banco é obrigatória.");
        this.usuario = Objects.requireNonNull(usuario, "Usuário do banco é obrigatório.");
        this.senha = senha == null ? "" : senha;
    }

    public static ConfiguracaoBanco carregarDeVariaveisAmbiente() {
        String url = obterOuPadrao("GESTOR_DB_URL", "jdbc:mysql://localhost:3306/gestor_alugueis_db");
        String user = obterOuPadrao("GESTOR_DB_USER", "root");
        String pass = System.getenv("GESTOR_DB_PASS");
        return new ConfiguracaoBanco(url, user, pass == null ? "" : pass);
    }

    private static String obterOuPadrao(String chave, String padrao) {
        String valor = System.getenv(chave);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }
}
