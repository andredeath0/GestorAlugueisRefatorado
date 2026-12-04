package gestoralugueis.infrastructure;

import gestoralugueis.exception.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Fábrica de conexões MySQL desacoplada de interface gráfica.
 * Em caso de falha, lança {@link PersistenciaException} em vez de abrir diálogos Swing ou retornar null.
 */
public class FabricaConexaoMySQL implements FabricaConexao {

    private final ConfiguracaoBanco configuracao;

    public FabricaConexaoMySQL(ConfiguracaoBanco configuracao) {
        this.configuracao = Objects.requireNonNull(configuracao, "Configuração do banco é obrigatória.");
    }

    @Override
    public Connection obterConexao() {
        try {
            return DriverManager.getConnection(
                    configuracao.getUrl(),
                    configuracao.getUsuario(),
                    configuracao.getSenha());
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Falha ao conectar ao banco de dados MySQL em '" + configuracao.getUrl() + "': " + e.getMessage(),
                    e);
        }
    }
}
