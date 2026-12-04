package gestoralugueis.infrastructure;

import java.sql.Connection;

/**
 * Contrato de fábrica de conexões JDBC (DIP / Factory Method).
 */
public interface FabricaConexao {

    Connection obterConexao();
}
