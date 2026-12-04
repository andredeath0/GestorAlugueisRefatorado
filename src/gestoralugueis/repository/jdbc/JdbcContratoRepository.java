package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Contrato;
import gestoralugueis.model.Imovel;
import gestoralugueis.model.Locatario;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.Vila;
import gestoralugueis.model.enums.PerfilUsuario;
import gestoralugueis.model.enums.StatusContrato;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.repository.ContratoRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de contratos alinhada ao schema MySQL.
 */
public class JdbcContratoRepository implements ContratoRepository {

    private static final String SELECT_BASE = """
            SELECT c.id_contrato, c.data_inicio, c.data_fim, c.valor_mensal, c.status_contrato,
                   i.id_imovel, i.numero_apartamento, i.valor_aluguel, i.status AS imovel_status,
                   v.id_vila, v.endereco, v.bairro, v.cidade, v.estado, v.cep,
                   l.id_locatario, l.nome AS loc_nome, l.cpf, l.telefone, l.email,
                   u.id_usuario, u.nome AS usu_nome, u.login, u.senha, u.perfil
            FROM contrato c
            INNER JOIN imovel i ON i.id_imovel = c.imovel_id_imovel
            INNER JOIN vila v ON v.id_vila = i.vila_id_vila
            INNER JOIN locatario l ON l.id_locatario = c.locatario_id_locatario
            INNER JOIN usuario u ON u.id_usuario = c.usuario_id_usuario
            """;

    private final FabricaConexao fabricaConexao;

    public JdbcContratoRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Contrato salvar(Contrato contrato) {
        String sql = """
                INSERT INTO contrato
                (data_inicio, data_fim, valor_mensal, status_contrato, usuario_id_usuario, imovel_id_imovel, locatario_id_locatario)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherStatement(stmt, contrato);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    contrato.setIdContrato(keys.getInt(1));
                }
            }
            return contrato;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public Contrato atualizar(Contrato contrato) {
        String sql = """
                UPDATE contrato
                SET data_inicio = ?, data_fim = ?, valor_mensal = ?, status_contrato = ?,
                    usuario_id_usuario = ?, imovel_id_imovel = ?, locatario_id_locatario = ?
                WHERE id_contrato = ?
                """;
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherStatement(stmt, contrato);
            stmt.setInt(8, contrato.getIdContrato());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Contrato não encontrado (ID " + contrato.getIdContrato() + ").");
            }
            return contrato;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM contrato WHERE id_contrato = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Contrato> buscarPorId(Integer id) {
        String sql = SELECT_BASE + " WHERE c.id_contrato = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar contrato por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Contrato> listarTodos() {
        return executarConsultaLista(SELECT_BASE + " ORDER BY c.id_contrato", null);
    }

    @Override
    public List<Contrato> listarPorStatus(StatusContrato status) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE c.status_contrato = ? ORDER BY c.id_contrato",
                stmt -> stmt.setString(1, status.getValorBanco()));
    }

    @Override
    public List<Contrato> listarPorLocatario(int idLocatario) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE c.locatario_id_locatario = ? ORDER BY c.id_contrato",
                stmt -> stmt.setInt(1, idLocatario));
    }

    private static void preencherStatement(PreparedStatement stmt, Contrato contrato) throws SQLException {
        stmt.setDate(1, Date.valueOf(contrato.getDataInicio()));
        stmt.setDate(2, Date.valueOf(contrato.getDataFim()));
        stmt.setBigDecimal(3, contrato.getValorMensal());
        stmt.setString(4, contrato.getStatusContrato().getValorBanco());
        stmt.setInt(5, contrato.getUsuario().getIdUsuario());
        stmt.setInt(6, contrato.getImovel().getIdImovel());
        stmt.setInt(7, contrato.getLocatario().getIdLocatario());
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }

    private List<Contrato> executarConsultaLista(String sql, StatementBinder binder) {
        List<Contrato> lista = new ArrayList<>();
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
            throw new PersistenciaException("Erro ao consultar contratos: " + e.getMessage(), e);
        }
    }

    static Contrato mapear(ResultSet rs) throws SQLException {
        Vila vila = JdbcVilaRepository.mapear(rs);
        Imovel imovel = new Imovel(
                rs.getInt("id_imovel"),
                vila,
                rs.getInt("numero_apartamento"),
                rs.getBigDecimal("valor_aluguel"),
                StatusImovel.fromString(rs.getString("imovel_status")));
        Locatario locatario = new Locatario(
                rs.getInt("id_locatario"),
                rs.getString("loc_nome"),
                rs.getString("cpf"),
                rs.getString("telefone"),
                rs.getString("email"));
        Usuario usuario = new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("usu_nome"),
                rs.getString("login"),
                rs.getString("senha"),
                PerfilUsuario.fromString(rs.getString("perfil")));
        return new Contrato(
                rs.getInt("id_contrato"),
                imovel,
                locatario,
                usuario,
                rs.getDate("data_inicio").toLocalDate(),
                rs.getDate("data_fim").toLocalDate(),
                rs.getBigDecimal("valor_mensal"),
                StatusContrato.fromString(rs.getString("status_contrato")));
    }
}
