package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Vila;
import gestoralugueis.repository.VilaRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de vilas alinhada ao schema MySQL.
 */
public class JdbcVilaRepository implements VilaRepository {

    private final FabricaConexao fabricaConexao;

    public JdbcVilaRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Vila salvar(Vila vila) {
        String sql = "INSERT INTO vila (endereco, bairro, cidade, estado, cep) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherStatement(stmt, vila);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    vila.setIdVila(keys.getInt(1));
                }
            }
            return vila;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar vila: " + e.getMessage(), e);
        }
    }

    @Override
    public Vila atualizar(Vila vila) {
        String sql = "UPDATE vila SET endereco = ?, bairro = ?, cidade = ?, estado = ?, cep = ? WHERE id_vila = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherStatement(stmt, vila);
            stmt.setInt(6, vila.getIdVila());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Vila não encontrada (ID " + vila.getIdVila() + ").");
            }
            return vila;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar vila: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM vila WHERE id_vila = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover vila: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Vila> buscarPorId(Integer id) {
        String sql = "SELECT id_vila, endereco, bairro, cidade, estado, cep FROM vila WHERE id_vila = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar vila por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Vila> listarTodos() {
        String sql = "SELECT id_vila, endereco, bairro, cidade, estado, cep FROM vila ORDER BY id_vila";
        List<Vila> lista = new ArrayList<>();
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar vilas: " + e.getMessage(), e);
        }
    }

    private static void preencherStatement(PreparedStatement stmt, Vila vila) throws SQLException {
        stmt.setString(1, vila.getEndereco());
        stmt.setString(2, vila.getBairro());
        stmt.setString(3, vila.getCidade());
        stmt.setString(4, vila.getEstado());
        stmt.setString(5, vila.getCep());
    }

    static Vila mapear(ResultSet rs) throws SQLException {
        return new Vila(
                rs.getInt("id_vila"),
                rs.getString("endereco"),
                rs.getString("bairro"),
                rs.getString("cidade"),
                rs.getString("estado"),
                rs.getString("cep"));
    }
}
