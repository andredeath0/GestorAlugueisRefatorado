package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.enums.PerfilUsuario;
import gestoralugueis.repository.UsuarioRepository;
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
 * Implementação JDBC do repositório de usuários alinhada ao schema MySQL.
 */
public class JdbcUsuarioRepository implements UsuarioRepository {

    private final FabricaConexao fabricaConexao;

    public JdbcUsuarioRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nome, login, senha, perfil) VALUES (?, ?, ?, ?)";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getLogin());
            stmt.setString(3, usuario.getSenhaHash());
            stmt.setString(4, usuario.getPerfil().getValorBanco());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    usuario.setIdUsuario(keys.getInt(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public Usuario atualizar(Usuario usuario) {
        String sql = "UPDATE usuario SET nome = ?, login = ?, senha = ?, perfil = ? WHERE id_usuario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getLogin());
            stmt.setString(3, usuario.getSenhaHash());
            stmt.setString(4, usuario.getPerfil().getValorBanco());
            stmt.setInt(5, usuario.getIdUsuario());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Usuário não encontrado (ID " + usuario.getIdUsuario() + ").");
            }
            return usuario;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(Integer id) {
        String sql = "SELECT id_usuario, nome, login, senha, perfil FROM usuario WHERE id_usuario = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuário por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        String sql = "SELECT id_usuario, nome, login, senha, perfil FROM usuario WHERE login = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, login);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuário por login: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT id_usuario, nome, login, senha, perfil FROM usuario ORDER BY id_usuario";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar usuários: " + e.getMessage(), e);
        }
    }

    static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nome"),
                rs.getString("login"),
                rs.getString("senha"),
                PerfilUsuario.fromString(rs.getString("perfil")));
    }
}
