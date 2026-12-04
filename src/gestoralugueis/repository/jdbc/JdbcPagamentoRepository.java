package gestoralugueis.repository.jdbc;

import gestoralugueis.exception.EntidadeNaoEncontradaException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.model.Contrato;
import gestoralugueis.model.Pagamento;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.enums.PerfilUsuario;
import gestoralugueis.model.enums.StatusPagamento;
import gestoralugueis.repository.PagamentoRepository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de pagamentos alinhada ao schema MySQL.
 */
public class JdbcPagamentoRepository implements PagamentoRepository {

    private static final String SELECT_BASE = """
            SELECT p.id_pagamento, p.data_pagamento, p.valor_pago, p.status_pagamento,
                   up.id_usuario AS pg_usu_id, up.nome AS pg_usu_nome, up.login AS pg_usu_login,
                   up.senha AS pg_usu_senha, up.perfil AS pg_usu_perfil,
                   c.id_contrato, c.data_inicio, c.data_fim, c.valor_mensal, c.status_contrato,
                   i.id_imovel, i.numero_apartamento, i.valor_aluguel, i.status AS imovel_status,
                   v.id_vila, v.endereco, v.bairro, v.cidade, v.estado, v.cep,
                   l.id_locatario, l.nome AS loc_nome, l.cpf, l.telefone, l.email,
                   u.id_usuario, u.nome AS usu_nome, u.login, u.senha, u.perfil
            FROM pagamento p
            INNER JOIN usuario up ON up.id_usuario = p.usuario_id_usuario
            INNER JOIN contrato c ON c.id_contrato = p.contrato_id_contrato
            INNER JOIN imovel i ON i.id_imovel = c.imovel_id_imovel
            INNER JOIN vila v ON v.id_vila = i.vila_id_vila
            INNER JOIN locatario l ON l.id_locatario = c.locatario_id_locatario
            INNER JOIN usuario u ON u.id_usuario = c.usuario_id_usuario
            """;

    private final FabricaConexao fabricaConexao;

    public JdbcPagamentoRepository(FabricaConexao fabricaConexao) {
        this.fabricaConexao = Objects.requireNonNull(fabricaConexao);
    }

    @Override
    public Pagamento salvar(Pagamento pagamento) {
        String sql = """
                INSERT INTO pagamento
                (data_pagamento, valor_pago, status_pagamento, usuario_id_usuario, contrato_id_contrato)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherStatement(stmt, pagamento);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    pagamento.setIdPagamento(keys.getInt(1));
                }
            }
            return pagamento;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar pagamento: " + e.getMessage(), e);
        }
    }

    @Override
    public Pagamento atualizar(Pagamento pagamento) {
        String sql = """
                UPDATE pagamento
                SET data_pagamento = ?, valor_pago = ?, status_pagamento = ?,
                    usuario_id_usuario = ?, contrato_id_contrato = ?
                WHERE id_pagamento = ?
                """;
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            preencherStatement(stmt, pagamento);
            stmt.setInt(6, pagamento.getIdPagamento());
            if (stmt.executeUpdate() == 0) {
                throw new EntidadeNaoEncontradaException("Pagamento não encontrado (ID " + pagamento.getIdPagamento() + ").");
            }
            return pagamento;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar pagamento: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean remover(Integer id) {
        String sql = "DELETE FROM pagamento WHERE id_pagamento = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover pagamento: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pagamento> buscarPorId(Integer id) {
        String sql = SELECT_BASE + " WHERE p.id_pagamento = ?";
        try (Connection con = fabricaConexao.obterConexao();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pagamento por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pagamento> listarTodos() {
        return executarConsultaLista(SELECT_BASE + " ORDER BY p.id_pagamento", null);
    }

    @Override
    public List<Pagamento> listarPorContrato(int idContrato) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE p.contrato_id_contrato = ? ORDER BY p.id_pagamento",
                stmt -> stmt.setInt(1, idContrato));
    }

    @Override
    public List<Pagamento> listarPorStatus(StatusPagamento status) {
        return executarConsultaLista(
                SELECT_BASE + " WHERE p.status_pagamento = ? ORDER BY p.id_pagamento",
                stmt -> stmt.setString(1, status.getValorBanco()));
    }

    private static void preencherStatement(PreparedStatement stmt, Pagamento pagamento) throws SQLException {
        LocalDate dataBanco = pagamento.getDataPagamento() != null
                ? pagamento.getDataPagamento()
                : pagamento.getDataVencimento();
        stmt.setDate(1, Date.valueOf(dataBanco));
        stmt.setBigDecimal(2, pagamento.getValorPago());
        stmt.setString(3, pagamento.getStatusPagamento().getValorBanco());
        stmt.setInt(4, pagamento.getUsuario().getIdUsuario());
        stmt.setInt(5, pagamento.getContrato().getIdContrato());
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }

    private List<Pagamento> executarConsultaLista(String sql, StatementBinder binder) {
        List<Pagamento> lista = new ArrayList<>();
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
            throw new PersistenciaException("Erro ao consultar pagamentos: " + e.getMessage(), e);
        }
    }

    private static Pagamento mapear(ResultSet rs) throws SQLException {
        Contrato contrato = JdbcContratoRepository.mapear(rs);
        Usuario usuarioPagamento = new Usuario(
                rs.getInt("pg_usu_id"),
                rs.getString("pg_usu_nome"),
                rs.getString("pg_usu_login"),
                rs.getString("pg_usu_senha"),
                PerfilUsuario.fromString(rs.getString("pg_usu_perfil")));
        Date dataSql = rs.getDate("data_pagamento");
        LocalDate data = dataSql != null ? dataSql.toLocalDate() : LocalDate.now();
        BigDecimal valorPago = rs.getBigDecimal("valor_pago");
        StatusPagamento status = StatusPagamento.fromString(rs.getString("status_pagamento"));
        LocalDate dataPagamentoEfetivo = status == StatusPagamento.PAGO ? data : null;
        return new Pagamento(
                rs.getInt("id_pagamento"),
                contrato,
                usuarioPagamento,
                data,
                dataPagamentoEfetivo,
                contrato.getValorMensal(),
                valorPago,
                status);
    }
}
