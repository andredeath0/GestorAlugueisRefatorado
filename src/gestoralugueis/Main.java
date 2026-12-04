package gestoralugueis;

import gestoralugueis.exception.AutenticacaoException;
import gestoralugueis.exception.PersistenciaException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.exception.ValidacaoException;
import gestoralugueis.infrastructure.ConfiguracaoBanco;
import gestoralugueis.infrastructure.FabricaConexao;
import gestoralugueis.infrastructure.FabricaConexaoMySQL;
import gestoralugueis.model.Contrato;
import gestoralugueis.model.Imovel;
import gestoralugueis.model.Locatario;
import gestoralugueis.model.Pagamento;
import gestoralugueis.model.ResumoDashboard;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.Vila;
import gestoralugueis.model.enums.PerfilUsuario;
import gestoralugueis.model.enums.StatusContrato;
import gestoralugueis.model.enums.StatusImovel;
import gestoralugueis.model.enums.StatusPagamento;
import gestoralugueis.repository.ContratoRepository;
import gestoralugueis.repository.ImovelRepository;
import gestoralugueis.repository.LocatarioRepository;
import gestoralugueis.repository.PagamentoRepository;
import gestoralugueis.repository.UsuarioRepository;
import gestoralugueis.repository.VilaRepository;
import gestoralugueis.repository.memory.InMemoryContratoRepository;
import gestoralugueis.repository.memory.InMemoryImovelRepository;
import gestoralugueis.repository.memory.InMemoryLocatarioRepository;
import gestoralugueis.repository.memory.InMemoryPagamentoRepository;
import gestoralugueis.repository.memory.InMemoryUsuarioRepository;
import gestoralugueis.repository.memory.InMemoryVilaRepository;
import gestoralugueis.security.CriptografiaSenha;
import gestoralugueis.security.CriptografiaSha256;
import gestoralugueis.service.AutenticacaoService;
import gestoralugueis.service.ContratoService;
import gestoralugueis.service.DashboardService;
import gestoralugueis.service.ImovelService;
import gestoralugueis.service.LocatarioService;
import gestoralugueis.service.PagamentoService;
import gestoralugueis.service.VilaService;
import gestoralugueis.strategy.PagamentoComDescontoPontualidadePolitica;
import gestoralugueis.strategy.PagamentoComMultaAtrasoPolitica;
import gestoralugueis.strategy.PagamentoEmDiaPolitica;
import gestoralugueis.validation.ValidadorContrato;
import gestoralugueis.validation.ValidadorImovel;
import gestoralugueis.validation.ValidadorLocatario;
import gestoralugueis.validation.ValidadorPagamento;
import gestoralugueis.validation.ValidadorVila;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Ponto de entrada e suíte de testes automatizados no método main()
 * validando as regras de negócio desacopladas do Java Swing.
 */
public class Main {

    private static int totalTestes = 0;
    private static int testesPassaram = 0;
    private static int testesFalharam = 0;

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("  GESTOR DE ALUGUEIS REFATORADO (SOLID) - SUITE DE TESTES MAIN   ");
        System.out.println("=================================================================");

        // Composição de dependências (Injeção manual / DIP)
        UsuarioRepository usuarioRepo = new InMemoryUsuarioRepository();
        VilaRepository vilaRepo = new InMemoryVilaRepository();
        ImovelRepository imovelRepo = new InMemoryImovelRepository();
        LocatarioRepository locatarioRepo = new InMemoryLocatarioRepository();
        ContratoRepository contratoRepo = new InMemoryContratoRepository();
        PagamentoRepository pagamentoRepo = new InMemoryPagamentoRepository();

        CriptografiaSenha criptografia = new CriptografiaSha256();
        AutenticacaoService autenticacaoService = new AutenticacaoService(usuarioRepo, criptografia);
        VilaService vilaService = new VilaService(vilaRepo, new ValidadorVila());
        ImovelService imovelService = new ImovelService(imovelRepo, vilaRepo, new ValidadorImovel());
        LocatarioService locatarioService = new LocatarioService(locatarioRepo, new ValidadorLocatario());
        ContratoService contratoService = new ContratoService(
                contratoRepo, imovelRepo, locatarioRepo, usuarioRepo, new ValidadorContrato());
        PagamentoService pagamentoService = new PagamentoService(
                pagamentoRepo, contratoRepo, usuarioRepo, new ValidadorPagamento());
        DashboardService dashboardService = new DashboardService(imovelRepo, contratoRepo, pagamentoRepo);

        // 1. Testes de Autenticação e Criptografia
        Usuario admin = executar("1. Cadastro de usuário com hash SHA-256 (nunca senha em texto plano)", () -> {
            Usuario u = autenticacaoService.cadastrarUsuario("Administrador", "admin", "123456", PerfilUsuario.ADMIN);
            assertTrue(u.getIdUsuario() > 0, "ID do usuário deve ser gerado.");
            assertTrue(!"123456".equals(u.getSenhaHash()), "Senha não pode ser armazenada em texto plano.");
            assertTrue(u.getSenhaHash().length() == 64, "Hash SHA-256 deve ter 64 caracteres.");
            assertTrue(!u.toString().contains(u.getSenhaHash()), "toString() não deve expor hash da senha.");
            return u;
        });

        executar("2. Autenticação válida com credenciais corretas", () -> {
            Usuario autenticado = autenticacaoService.autenticar("admin", "123456");
            assertEquals("admin", autenticado.getLogin(), "Login autenticado deve ser admin.");
            return autenticado;
        });

        executarExcecao("3. Rejeição de senha incorreta na autenticação", AutenticacaoException.class,
                () -> autenticacaoService.autenticar("admin", "senhaErrada"));

        executarExcecao("4. Rejeição de usuário inexistente na autenticação", AutenticacaoException.class,
                () -> autenticacaoService.autenticar("naoexiste", "123456"));

        // 2. Testes de Vilas
        Vila vilaCentro = executar("5. Cadastro e listagem de vila válida (normalizando UF e CEP)", () -> {
            Vila v = vilaService.cadastrar(new Vila(0, "Rua das Flores, 100", "Centro", "São Paulo", "sp", "01001-000"));
            assertEquals("SP", v.getEstado(), "UF deve ser normalizada para maiúsculas.");
            assertEquals("01001000", v.getCep(), "CEP deve ser normalizado para 8 dígitos.");
            assertEquals(1, vilaService.listarTodas().size(), "Deve existir 1 vila cadastrada.");
            return v;
        });

        executarExcecao("6. Rejeição de vila com CEP e UF inválidos", ValidacaoException.class,
                () -> vilaService.cadastrar(new Vila(0, "Rua X", "Bairro", "Cidade", "SAO", "123")));

        // 3. Testes de Imóveis
        Imovel ap101 = executar("7. Cadastro de imóvel válido disponível", () -> {
            Imovel im = imovelService.cadastrar(vilaCentro.getIdVila(), 101, new BigDecimal("1200.00"));
            assertEquals(StatusImovel.DISPONIVEL, im.getStatus(), "Novo imóvel deve iniciar DISPONIVEL.");
            return im;
        });

        Imovel ap102 = executar("8. Cadastro de segundo imóvel e listagem de disponíveis", () -> {
            Imovel im = imovelService.cadastrar(vilaCentro.getIdVila(), 102, new BigDecimal("1500.00"));
            assertEquals(2, imovelService.listarDisponiveis().size(), "Devem existir 2 imóveis disponíveis.");
            return im;
        });

        executarExcecao("9. Rejeição de apartamento duplicado na mesma vila", RegraNegocioException.class,
                () -> imovelService.cadastrar(vilaCentro.getIdVila(), 101, new BigDecimal("1400.00")));

        executarExcecao("10. Rejeição de imóvel com valor de aluguel <= 0", ValidacaoException.class,
                () -> imovelService.cadastrar(vilaCentro.getIdVila(), 103, BigDecimal.ZERO));

        // 4. Testes de Locatários (CRUD completo)
        Locatario carlos = executar("11. Cadastro de locatário com normalização de CPF", () -> {
            Locatario l = locatarioService.cadastrar(
                    new Locatario(0, "Carlos Silva", "111.111.111-11", "(11) 91111-1111", "carlos@email.com"));
            assertEquals("11111111111", l.getCpf(), "CPF deve ser normalizado sem pontuação.");
            return l;
        });

        Locatario ana = executar("12. Busca por CPF, atualização e exclusão de locatário", () -> {
            Locatario l2 = locatarioService.cadastrar(
                    new Locatario(0, "Ana Souza", "22222222222", "11988888888", "ana@email.com"));
            Locatario lTemp = locatarioService.cadastrar(
                    new Locatario(0, "Locatário Temporário", "33333333333", "11977777777", null));

            Locatario buscado = locatarioService.buscarPorCpf("222.222.222-22");
            assertEquals("Ana Souza", buscado.getNome(), "Busca por CPF deve retornar Ana Souza.");

            buscado.setTelefone("11999990000");
            locatarioService.atualizar(buscado);
            assertEquals("11999990000", locatarioService.buscarPorId(buscado.getIdLocatario()).getTelefone(),
                    "Telefone atualizado deve persistir.");

            assertTrue(locatarioService.remover(lTemp.getIdLocatario()), "Remoção do locatário temporário deve retornar true.");
            assertEquals(2, locatarioService.listarTodos().size(), "Devem restar 2 locatários.");
            return l2;
        });

        executarExcecao("13. Rejeição de CPF duplicado e CPF inválido", RegraNegocioException.class,
                () -> locatarioService.cadastrar(new Locatario(0, "Outro", "11111111111", "11912345678", null)));

        executarExcecao("14. Rejeição de CPF com tamanho inválido", ValidacaoException.class,
                () -> locatarioService.cadastrar(new Locatario(0, "Outro", "123", "11912345678", null)));

        // 5. Testes de Contratos
        Contrato contratoAp101 = executar("15. Registro de contrato ocupa imóvel automaticamente", () -> {
            Contrato c = contratoService.registrarContrato(
                    ap101.getIdImovel(), carlos.getIdLocatario(), admin.getIdUsuario(),
                    LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), new BigDecimal("1200.00"));
            assertEquals(StatusContrato.ATIVO, c.getStatusContrato(), "Contrato criado deve ficar ATIVO.");
            assertEquals(StatusImovel.OCUPADO, imovelService.buscarPorId(ap101.getIdImovel()).getStatus(),
                    "Imóvel deve mudar para OCUPADO.");
            return c;
        });

        executarExcecao("16. Bloqueio de novo contrato para imóvel já ocupado", RegraNegocioException.class,
                () -> contratoService.registrarContrato(
                        ap101.getIdImovel(), ana.getIdLocatario(), admin.getIdUsuario(),
                        LocalDate.of(2026, 2, 1), LocalDate.of(2026, 12, 31), new BigDecimal("1200.00")));

        executarExcecao("17. Rejeição de contrato com dataFim anterior à dataInicio", ValidacaoException.class,
                () -> contratoService.registrarContrato(
                        ap102.getIdImovel(), ana.getIdLocatario(), admin.getIdUsuario(),
                        LocalDate.of(2026, 6, 1), LocalDate.of(2026, 5, 1), new BigDecimal("1500.00")));

        // 6. Testes de Pagamentos com Strategy Pattern (OCP)
        executar("18. Pagamento em dia (Strategy PagamentoEmDiaPolitica)", () -> {
            Pagamento p = pagamentoService.registrarPagamento(
                    contratoAp101.getIdContrato(), admin.getIdUsuario(),
                    LocalDate.of(2026, 2, 5), LocalDate.of(2026, 2, 5),
                    new PagamentoEmDiaPolitica());
            assertBigDecimalEquals("1200.00", p.getValorPago(), "Valor em dia deve permanecer R$ 1200.00.");
            return p;
        });

        executar("19. Pagamento em atraso com multa 2% + juros 10 dias (Strategy)", () -> {
            // 1200 + 24 (2%) + 1200 * 0.00033 * 10 (3.96) = 1227.96
            Pagamento p = pagamentoService.registrarPagamento(
                    contratoAp101.getIdContrato(), admin.getIdUsuario(),
                    LocalDate.of(2026, 3, 5), LocalDate.of(2026, 3, 15),
                    new PagamentoComMultaAtrasoPolitica());
            assertBigDecimalEquals("1227.96", p.getValorPago(), "Valor com multa e juros deve ser R$ 1227.96.");
            return p;
        });

        executar("20. Pagamento antecipado com desconto 5% (Strategy)", () -> {
            // 1200 - 60 = 1140.00
            Pagamento p = pagamentoService.registrarPagamento(
                    contratoAp101.getIdContrato(), admin.getIdUsuario(),
                    LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 1),
                    new PagamentoComDescontoPontualidadePolitica());
            assertBigDecimalEquals("1140.00", p.getValorPago(), "Valor com desconto de 5% deve ser R$ 1140.00.");
            return p;
        });

        // Registra uma pendência para validar o Dashboard antes do encerramento
        executar("21. Registro de pendência de pagamento para alertas do Dashboard", () -> {
            Pagamento pend = pagamentoService.registrarPendencia(
                    contratoAp101.getIdContrato(), admin.getIdUsuario(),
                    LocalDate.of(2026, 5, 5), StatusPagamento.ATRASADO);
            assertEquals(StatusPagamento.ATRASADO, pend.getStatusPagamento(), "Status deve ser ATRASADO.");
            return pend;
        });

        // 7. Teste do Dashboard dinâmico
        executar("22. Consolidação dinâmica do ResumoDashboard (sem valores hardcoded)", () -> {
            ResumoDashboard resumo = dashboardService.gerarResumo();
            // Arrecadado = 1200.00 + 1227.96 + 1140.00 = 3567.96
            assertBigDecimalEquals("3567.96", resumo.getTotalArrecadado(), "Total arrecadado deve somar pagamentos quitados.");
            assertEquals(1L, resumo.getTotalPendencias(), "Deve contabilizar 1 pendência.");
            assertBigDecimalEquals("1200.00", resumo.getValorPendente(), "Valor pendente deve ser R$ 1200.00.");
            assertEquals(2L, resumo.getTotalImoveis(), "Total de imóveis deve ser 2.");
            assertEquals(1L, resumo.getImoveisOcupados(), "1 imóvel ocupado.");
            assertEquals(1L, resumo.getImoveisDisponiveis(), "1 imóvel disponível.");
            assertEquals(1L, resumo.getContratosAtivos(), "1 contrato ativo.");
            assertBigDecimalEquals("50.00", resumo.getTaxaOcupacaoPercentual(), "Taxa de ocupação deve ser 50.00%.");
            System.out.println("       -> " + resumo);
            return resumo;
        });

        // 8. Encerramento de contrato e bloqueio de pagamento em contrato encerrado
        executar("23. Encerramento de contrato libera imóvel para DISPONIVEL", () -> {
            Contrato encerrado = contratoService.encerrarContrato(contratoAp101.getIdContrato());
            assertEquals(StatusContrato.ENCERRADO, encerrado.getStatusContrato(), "Contrato deve ficar ENCERRADO.");
            assertEquals(StatusImovel.DISPONIVEL, imovelService.buscarPorId(ap101.getIdImovel()).getStatus(),
                    "Imóvel deve retornar para DISPONIVEL.");
            return encerrado;
        });

        executarExcecao("24. Bloqueio de pagamento em contrato já encerrado", RegraNegocioException.class,
                () -> pagamentoService.registrarPagamento(
                        contratoAp101.getIdContrato(), admin.getIdUsuario(),
                        LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 5),
                        new PagamentoEmDiaPolitica()));

        // 9. Teste da infraestrutura de conexão sem Swing (DIP / SRP)
        executarExcecao("25. FabricaConexaoMySQL sem servidor lança PersistenciaException (zero Swing/JOptionPane)",
                PersistenciaException.class, () -> {
                    FabricaConexao fabrica = new FabricaConexaoMySQL(
                            new ConfiguracaoBanco("jdbc:mysql://localhost:3399/inexistente", "root", ""));
                    fabrica.obterConexao();
                });

        // 10. Simulação de fluxo ponta a ponta reutilizável por camada Web (Controller REST/Servlet)
        executar("26. Fluxo ponta a ponta pronto para consumo por camada Web/Controller", () -> {
            List<Imovel> disponiveis = imovelService.listarDisponiveis();
            assertEquals(2, disponiveis.size(), "Ambos os imóveis devem estar disponíveis após encerramento.");
            Contrato novo = contratoService.registrarContrato(
                    ap102.getIdImovel(), ana.getIdLocatario(), admin.getIdUsuario(),
                    LocalDate.of(2026, 7, 1), LocalDate.of(2027, 6, 30), null);
            assertBigDecimalEquals("1500.00", novo.getValorMensal(), "Contrato sem valor explícito deve herdar aluguel do imóvel.");
            ResumoDashboard resumoAtualizado = dashboardService.gerarResumo();
            assertEquals(1L, resumoAtualizado.getContratosAtivos(), "Deve existir 1 novo contrato ativo.");
            return novo;
        });

        System.out.println("=================================================================");
        System.out.printf("RESUMO FINAL: %d testes executados | %d aprovados | %d falharam%n",
                totalTestes, testesPassaram, testesFalharam);
        System.out.println("=================================================================");

        if (testesFalharam > 0) {
            System.exit(1);
        }
    }

    @FunctionalInterface
    private interface BlocoTeste<T> {
        T executar() throws Exception;
    }

    @FunctionalInterface
    private interface BlocoAcao {
        void executar() throws Exception;
    }

    private static <T> T executar(String nome, BlocoTeste<T> bloco) {
        totalTestes++;
        try {
            T resultado = bloco.executar();
            testesPassaram++;
            System.out.println("[PASS] " + nome);
            return resultado;
        } catch (Throwable t) {
            testesFalharam++;
            System.err.println("[FAIL] " + nome + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
            return null;
        }
    }

    private static void executarExcecao(String nome, Class<? extends Throwable> tipoEsperado, BlocoAcao acao) {
        totalTestes++;
        try {
            acao.executar();
            testesFalharam++;
            System.err.println("[FAIL] " + nome + " -> Esperava " + tipoEsperado.getSimpleName() + ", mas nenhuma exceção foi lançada.");
        } catch (Throwable t) {
            if (tipoEsperado.isInstance(t)) {
                testesPassaram++;
                System.out.println("[PASS] " + nome + " (capturada: " + t.getMessage() + ")");
            } else {
                testesFalharam++;
                System.err.println("[FAIL] " + nome + " -> Esperava " + tipoEsperado.getSimpleName()
                        + ", mas recebeu " + t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        }
    }

    private static void assertTrue(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void assertEquals(Object esperado, Object atual, String mensagem) {
        if (!Objects.equals(esperado, atual)) {
            throw new AssertionError(mensagem + " [esperado=" + esperado + ", atual=" + atual + "]");
        }
    }

    private static void assertBigDecimalEquals(String esperado, BigDecimal atual, String mensagem) {
        BigDecimal exp = new BigDecimal(esperado);
        if (atual == null || exp.compareTo(atual) != 0) {
            throw new AssertionError(mensagem + " [esperado=" + esperado + ", atual=" + atual + "]");
        }
    }
}
