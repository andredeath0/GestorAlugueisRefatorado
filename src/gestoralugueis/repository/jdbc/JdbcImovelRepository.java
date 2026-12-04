package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Imovel;
import gestoralugueis.model.Vila;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.repository.ImovelRepository;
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
 * Implementação JDBC do repositório de imóveis alinhada ao schema MySQL.
 */
public class JdbcImovelRepository implements ImovelRepository {

    private static final String SELECT_BASE = """
            SELECT i.id_imovel, i.numero_apartamento, i.valor_aluguel, i.status,
                   v.id_vila, v.endereco, v.bairro, v.cidade, v.estado, v.cep
            FROM imovel i
            INNER JOIN vila v ON v.id_vila = i.vila_id_vila
            """;

    private final FabricaConexao fabricaConexao;

    public JdbcImovelRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Imovel salvar(Imovel imovel) {
        String sql = "INSERT INTO imovel (vila_id_vila, numero_apartamento, valor_aluguel, status) VALUES (?, ?, ?, ?)";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, imovel.getVila().getIdVila());
            stmt.setInt(2, imovel.getNumeroApartamento());
            stmt.setBigDecimal(3, imovel.getValorAluguel());
            stmt.setString(4, imovel.getStatus().getValorBanco());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    imovel.setIdImovel(keys.getInt(1));
                }
            }
            return imovel;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar imóvel: " + e.getMessage(), e);
        }
    }

    @Override
    public Imovel atualizar(Imovel imovel) {
        String sql = "UPDATE imovel SET vila_id_vila = ?, numero_apartamento = ?, valor_aluguel = ?, status = ? WHERE id_imovel = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, imovel.getVila().getIdVila());
            stmt.setInt(2, imovel.getNumeroApartamento());
            stmt.setBigDecimal(3, imovel.getValorAluguel());
            stmt.setString(4, imovel.getStatus().getValorBanco());
            stmt.setInt(5, imovel.getIdImovel());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Imóvel não encontrado (ID " + imovel.getIdImovel() + ").");
            }
            return imovel;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar imóvel: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM imovel WHERE id_imovel = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover imóvel: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Imovel> buscarPorId(Integer id) {
        String sql = SELECT_BASE + " WHERE i.id_imovel = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar imóvel por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Imovel> listarTodos() {
        return executarConsultaLista(SELECT_BASE + " ORDER BY i.id_imovel", null);
    }

    @Override
    public List<Imovel> listarPorStatus(StatusImovel status) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE i.status = ? ORDER BY i.id_imovel",
                stmt -> stmt.setString(1, status.getValorBanco()));
    }

    @Override
    public List<Imovel> listarPorVila(int idVila) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE i.vila_id_vila = ? ORDER BY i.numero_apartamento",
                stmt -> stmt.setInt(1, idVila));
    }

    @Override
    public boolean existeApartamentoNaVila(int idVila, int numeroApartamento) {
        String sql = "SELECT 1 FROM imovel WHERE vila_id_vila = ? AND numero_apartamento = ? LIMIT 1";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idVila);
            stmt.setInt(2, numeroApartamento);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar apartamento na vila: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }

    private List<Imovel> executarConsultaLista(String sql, StatementBinder binder) {
        List<Imovel> lista = new ArrayList<>();
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(stmt);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar imóveis: " + e.getMessage(), e);
        }
    }

    private static Imovel mapear(ResultSet rs) throws SQLException {
        Vila vila = JdbcVilaRepository.mapear(rs);
        return new Imovel(
                rs.getInt("id_imovel"),
                vila,
                rs.getInt("numero_apartamento"),
                rs.getBigDecimal("valor_aluguel"),
                StatusImovel.fromString(rs.getString("status")));
    }
}
