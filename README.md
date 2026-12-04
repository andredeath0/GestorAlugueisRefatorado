# Gestor de Aluguéis — Versão Refatorada (Etapa 6 - PI)

Projeto Java (Apache NetBeans / Ant, JDK 21) resultante da refatoração arquitetural do sistema desktop **GestorAlugueis**, preparando toda a camada de domínio, validação, regras de negócio, segurança e persistência para reutilização direta em um sistema **Web** (Servlets, Spring Boot ou Jakarta EE), com **zero acoplamento a Java Swing ou AWT**.

## Objetivos da Refatoração

- Separar completamente **regras de negócio**, **persistência** e **infraestrutura** da antiga interface desktop Swing (`TelaLogin`, `TelaDashboard`, `TelaCadastro`, `TelaPagamentos`, `ConexaoDB`).
- Aplicar os princípios **SOLID** (com ênfase em **SRP — Responsabilidade Única**).
- Eliminar *code smells* identificados no protótipo desktop (SQL dentro de `ActionListener`, dados hardcoded no Dashboard, credenciais hardcoded em `ConexaoDB`, `JOptionPane` na camada de conexão, senhas em texto plano, ausência de validação de entrada e efeitos colaterais ocultos em construtores).
- Viabilizar testes automatizados independentes de banco de dados ou interface gráfica diretamente no método `main()`.

## Estrutura de Pacotes

```text
src/gestoralugueis/
├── Main.java                         # Suíte com 26 testes automatizados ponta a ponta
├── exception/                        # Hierarquia de exceções de domínio e persistência
├── infrastructure/                   # ConfiguracaoBanco, FabricaConexao, FabricaConexaoMySQL
├── model/                            # Entidades de domínio e DTO ResumoDashboard
│   └── enums/                        # PerfilUsuario, StatusImovel, StatusContrato, StatusPagamento
├── repository/                       # Contratos segregados (Leitura, Escrita, Crud e específicos)
│   ├── jdbc/                         # Implementações MySQL alinhadas a banco_gestor_alugueis.sql
│   └── memory/                       # Implementações em memória (LinkedHashMap + AtomicInteger)
├── security/                         # CriptografiaSenha e CriptografiaSha256
├── service/                          # Camada de serviços (Autenticação, Vila, Imóvel, Locatário, Contrato, Pagamento, Dashboard)
├── strategy/                         # Políticas de cálculo de pagamento (Padrão Strategy / OCP)
└── validation/                       # Validadores especializados por entidade
```

## Princípios SOLID e Padrões Aplicados

- **SRP (Single Responsibility):** Cada classe possui um único motivo de mudança (modelos representam estado/comportamento do domínio; validadores validam; repositórios persistem; serviços coordenam casos de uso; `FabricaConexaoMySQL` apenas cria conexões).
- **OCP (Open/Closed):** `PoliticaCalculoPagamento` (Strategy) e `Validador<T>` permitem adicionar novas regras de cálculo (multa, juros, desconto) e novas validações sem alterar os serviços existentes.
- **LSP (Liskov Substitution):** Repositórios `InMemory*` e `Jdbc*` implementam rigorosamente os mesmos contratos de `repository.*`, podendo ser trocados sem impactar `service.*`.
- **ISP (Interface Segregation):** Interfaces divididas em `LeituraRepository<T, ID>` e `EscritaRepository<T, ID>` antes de compor `CrudRepository<T, ID>`, além de interfaces focadas como `CriptografiaSenha` e `FabricaConexao`.
- **DIP (Dependency Inversion):** Todos os serviços recebem interfaces via construtor (injeção de dependência), sem instanciar classes concretas de banco ou memória.
- **Padrões de Projeto:** *Repository*, *Service Layer*, *Strategy*, *Factory Method* e *DTO* (`ResumoDashboard`).

## Como Abrir e Executar no NetBeans

1. No Apache NetBeans, clique em **File → Open Project...** e selecione a pasta `GestorAlugueisRefatorado`.
2. Certifique-se de que o JDK 21 (ou superior) esteja configurado no projeto.
3. Clique em **Run Project** (ou execute `gestoralugueis.Main`) para rodar os 26 testes automatizados no console.

### Execução via linha de comando

```powershell
javac -encoding UTF-8 --release 21 -d build\classes (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName)
java -cp build\classes gestoralugueis.Main
```

## Banco de Dados MySQL (Opcional para Uso em Produção / Web)

O script `banco_gestor_alugueis.sql` contém a estrutura das tabelas (`usuario`, `vila`, `imovel`, `locatario`, `contrato`, `pagamento`). As implementações `Jdbc*Repository` utilizam `ConfiguracaoBanco.carregarDeVariaveisAmbiente()`:

- `GESTOR_DB_URL` (padrão: `jdbc:mysql://localhost:3306/gestor_alugueis_db`)
- `GESTOR_DB_USER` (padrão: `root`)
- `GESTOR_DB_PASS` (padrão: vazio)

Para executar com MySQL real, adicione o JAR do `mysql-connector-j` às bibliotecas do projeto no NetBeans.
