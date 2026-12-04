package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Locatario;
import gestoralugueis.repository.LocatarioRepository;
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
 * Implementação JDBC do repositório de locatários alinhada ao schema MySQL.
 */
public class JdbcLocatarioRepository implements LocatarioRepository {

    private final FabricaConexao fabricaConexao;

    public JdbcLocatarioRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Locatario salvar(Locatario locatario) {
        String sql = "INSERT INTO locatario (nome, cpf, telefone, email) VALUES (?, ?, ?, ?)";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherStatement(stmt, locatario);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    locatario.setIdLocatario(keys.getInt(1));
                }
            }
            return locatario;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar locatário: " + e.getMessage(), e);
        }
    }

    @Override
    public Locatario atualizar(Locatario locatario) {
        String sql = "UPDATE locatario SET nome = ?, cpf = ?, telefone = ?, email = ? WHERE id_locatario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherStatement(stmt, locatario);
            stmt.setInt(5, locatario.getIdLocatario());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Locatário não encontrado (ID " + locatario.getIdLocatario() + ").");
            }
            return locatario;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar locatário: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM locatario WHERE id_locatario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover locatário: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Locatario> buscarPorId(Integer id) {
        String sql = "SELECT id_locatario, nome, cpf, telefone, email FROM locatario WHERE id_locatario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar locatário por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Locatario> buscarPorCpf(String cpf) {
        String sql = "SELECT id_locatario, nome, cpf, telefone, email FROM locatario WHERE cpf = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar locatário por CPF: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Locatario> listarTodos() {
        String sql = "SELECT id_locatario, nome, cpf, telefone, email FROM locatario ORDER BY id_locatario";
        List<Locatario> lista = new ArrayList<>();
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar locatários: " + e.getMessage(), e);
        }
    }

    private static void preencherStatement(PreparedStatement stmt, Locatario locatario) throws SQLException {
        stmt.setString(1, locatario.getNome());
        stmt.setString(2, locatario.getCpf());
        stmt.setString(3, locatario.getTelefone());
        stmt.setString(4, locatario.getEmail());
    }

    static Locatario mapear(ResultSet rs) throws SQLException {
        return new Locatario(
                rs.getInt("id_locatario"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("telefone"),
                rs.getString("email"));
    }
}
