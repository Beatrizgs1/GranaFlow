# Relatório técnico — GranaFlow

Programação Mobile · Prof. Msc. Marnes Cassule · UNASP-SP · 2026/2
Autora: Beatriz Goncalves

## 1. Visão geral

O GranaFlow é um app de finanças pessoais para jovens adultos e estudantes que querem entender para onde vai o dinheiro sem usar planilhas. A proposta é mostrar o dinheiro como um fluxo: o saldo fica no centro, as categorias em volta, as movimentações aparecem numa linha do tempo e as metas viram missões com nível e XP.

O app tem cinco telas, todas vindas do protótipo do Figma Make: Login, Fluxo, Movimentos, Metas e Perfil. Formulários e confirmações que o protótipo não detalhava (novo lançamento, nova missão, agenda de previstas, troca de senha) foram feitos como bottom sheets e diálogos dentro dessas telas, para não criar telas novas fora do design.

## 2. Arquitetura

Usei **MVVM com camadas**, como visto em aula:

| Camada | Pasta | Responsabilidade |
|---|---|---|
| UI | `presentation/`, `ui/theme/` | Desenhar a tela em Compose e repassar ações do usuário ao ViewModel |
| ViewModel | `presentation/*/…ViewModel.kt` | Guardar o estado da tela em `StateFlow`, validar entradas e chamar os repositórios |
| Domínio | `domain/` | Regras puras: saldo, totais, progresso das metas, XP, nível e conquistas |
| Dados | `data/local`, `data/remote`, `data/repository` | Room, Ktor e repositórios que escondem de onde o dado vem |
| Injeção | `di/AppContainer.kt` | Cria banco, cliente HTTP e repositórios uma única vez |

O fluxo de dados é sempre o mesmo. O usuário toca em algo, a tela chama uma função do ViewModel, o ViewModel chama o repositório, o Room salva e emite a lista nova por um `Flow`, e o ViewModel recalcula o estado com `combine` e o publica num `StateFlow`. A tela observa com `collectAsStateWithLifecycle()` e se redesenha sozinha. Por isso nenhuma tela precisa "recarregar" depois de salvar.

**Por que injeção manual e não Hilt?** O app tem poucas dependências (um banco, um cliente HTTP, três repositórios e a sessão). Um `AppContainer` criado na `Application` resolve isso com uma classe só, sem anotações nem geração de código, e fica fácil de explicar. Os ViewModels são criados por uma `viewModelFactory` (`AppViewModelProvider`) que busca as dependências no container.

**Interface `Session`.** A sessão (usuário logado e tema) é uma interface implementada por `SessionManager`, que usa SharedPreferences. Nos testes uso uma `FakeSession` em memória, então dá para testar o ViewModel sem um `Context` do Android.

## 3. Persistência: por que Room

O enunciado exige um banco de dados de verdade. Escolhi o **Room** porque:

- os dados são **relacionais**: um usuário tem muitas movimentações e muitas metas. Com chave estrangeira e `onDelete = CASCADE`, o próprio banco garante essa ligação;
- o app precisa funcionar **offline**, e informação financeira pessoal não precisa sair do celular;
- o Room verifica as consultas SQL **na compilação**, então um erro de digitação numa query não chega a virar crash;
- ele devolve `Flow`, o que combina com StateFlow e Compose;
- `withTransaction` permite operações atômicas. Ao guardar dinheiro numa missão, o app atualiza a meta **e** cria a saída "Investi" na mesma transação. Se uma das duas falhar, nenhuma é salva.

O Firestore foi descartado porque exigiria conta, login online e configuração do Firebase, sem necessidade para um app de uso individual.

**Tabelas**

| Tabela | Campos principais |
|---|---|
| `users` | id, name, email (único), passwordHash, salt, createdAt, photoPath |
| `transactions` | id, userId, title, category, amountCents, type (INCOME/EXPENSE), dateMillis, planned |
| `goals` | id, userId, title, icon, savedCents, targetCents, createdAt |

**Dinheiro em centavos (`Long`).** Um `Double` não representa 0,10 exatamente, e somar muitos valores acumula erro. Guardando R$ 39,90 como `3990` as somas são exatas. A conversão do texto digitado usa `BigDecimal` (`Money.parse`), que aceita "1.234,56" e "10.5" e recusa zero, negativos e texto inválido.

**Senhas.** A senha nunca é salva. O app guarda um hash PBKDF2-SHA256 com *salt* aleatório (`PasswordHasher`). Na comparação uso `MessageDigest.isEqual` para não vazar informação pelo tempo de resposta.

## 4. API externa com Ktor

**Necessidade.** As metas mostram quanto o usuário já guardou. Para dar contexto a esse valor, o app consulta a **taxa Selic meta** no Banco Central e estima quanto o valor guardado renderia em 12 meses. A API é pública, oficial, gratuita e não precisa de chave, então não existe credencial no código.

Endpoint: `https://api.bcb.gov.br/dados/serie/bcdata.sgs.432/dados/ultimos/1?formato=json`
Resposta: `[{"data":"dd/MM/aaaa","valor":"13.75"}]`

**Organização**

| Arquivo | Papel |
|---|---|
| `HttpClientFactory` | Cria o `HttpClient` com OkHttp, timeouts (10 s para conectar, 15 s para a requisição), JSON e `expectSuccess = true` |
| `BcbApi` | Faz o GET e devolve uma lista de `SelicDto` |
| `SelicDto` | DTO `@Serializable` com os campos `data` e `valor` |
| `RateRepository` | Converte o DTO para `SelicRate` (com `BigDecimal`), guarda em cache e transforma cada exceção numa mensagem clara |
| `GoalsViewModel` | Expõe `SelicUiState` (Loading, Success ou Error) e a função `loadSelic()` |

**Tratamento de falhas.** Timeout, falta de internet, erro HTTP (por exemplo 503), JSON inválido e lista vazia viram um `RateResult.Failure` com uma mensagem em português. Na tela, o card mostra "Selic indisponível", o motivo e o botão **Tentar de novo**. O resto da tela de Metas continua funcionando, porque a API é um complemento e não uma dependência. A `CancellationException` é relançada para não atrapalhar o cancelamento das corrotinas quando o usuário sai da tela.

A estimativa é simples e bruta: valor guardado × taxa anual. Ela não desconta imposto nem considera a variação da taxa, e a tela deixa isso claro com o texto "estimativa bruta".

## 5. Interface e Design System

- **Tokens** em `ui/theme`: `Color.kt` (verde-escuro, menta, azul-marinho da barra, vermelho e verde das movimentações), `Type.kt`, `Shape.kt` e `Dimens`.
- **Tema claro e escuro** com `GranaColors`, fornecido por `CompositionLocal`. O switch "Aparência" do Perfil troca o tema na hora e a escolha fica salva.
- **Componentes reutilizáveis**: `GranaTextField`, `PrimaryButton`, `GranaCard`, `HeaderIconButton` (com badge), `SelectChip`, `IconTile`, `DateBadge`, `Avatar`, `EmptyState`, `GranaBottomBar`, `TransactionSheet` e `AgendaSheet`.
- **Elementos desenhados com Canvas**: as linhas tracejadas e os anéis do círculo de saldo, o hexágono de nível e a linha pontilhada do mapa de missões.
- **Estados**: carregando (botão de login e card da Selic), vazio (sem movimentações, sem missões, nada previsto) e erro (mensagens em vermelho nos formulários e Snackbar).

## 6. Regras de negócio

| Regra | Implementação |
|---|---|
| Saldo | Receitas − despesas, contando só as movimentações confirmadas |
| Previstas | `planned = true`. Aparecem em "Próximo no fluxo" e na agenda, mas não entram no saldo até serem confirmadas |
| Fluxo do mês | Receitas − despesas do mês escolhido |
| Variação no mês | Saldo atual comparado ao saldo no início do mês |
| Sinal do mês | Fluxo deste mês comparado ao do mês anterior |
| Progresso da meta | guardado ÷ meta, limitado entre 0 e 100% |
| XP e nível | 1 XP a cada R$ 10 guardados, 140 XP por nível |
| Guardar na missão | Soma na meta e cria uma saída "Investi" na mesma transação |

Os testes conferem essas regras com os mesmos números do protótipo: o fluxo de junho dá + R$ 5.850,40, as metas ficam em 60%, 53% e 56%, o total guardado é R$ 9.800 e o nível é 08.

## 7. Qualidade e testes

| Teste | O que verifica |
|---|---|
| `FinanceCalculatorTest` | Saldo, previstas fora do saldo, agrupamento por categoria, progresso, XP e nível, rendimento, conversão de valores e validações |
| `AuthViewModelTest` | E-mail inválido, cadastro com login automático, senha errada e e-mail duplicado |
| `RateRepositoryTest` | Leitura correta da Selic e da URL, erro 503, lista vazia e JSON inválido (com `MockEngine`, sem internet) |
| `DatabaseTest` | CRUD de movimentação no Room, aporte na meta dentro de transação e separação dos dados por usuário |

Resultado da execução: **preencher depois de rodar** (`./gradlew test` e `./gradlew connectedAndroidTest`).

Outras proteções: entradas validadas antes de salvar, confirmação antes de excluir e de sair da conta, e foto de perfil reduzida antes de ser salva (para não estourar a memória). Também uso só uma permissão (INTERNET), `allowBackup = false` e build de release com R8 (`isMinifyEnabled`).

## 8. Desafios e soluções

| Desafio | Solução |
|---|---|
| Reproduzir o círculo de saldo com as categorias em volta | `BoxWithConstraints` + `Canvas` para as linhas, com cada categoria posicionada por porcentagem da largura e da altura, o que funciona em telas de tamanhos diferentes |
| Evitar erro de centavos | Valores em `Long` (centavos) e conversão com `BigDecimal` |
| Botões do Figma sem tela de destino (sino, ✨, "Ver agenda", "Ver todas") | Bottom sheets e diálogos dentro das telas existentes, sem criar telas novas |
| Login com Google sem Firebase | O botão mostra um aviso claro. A integração real fica como trabalho futuro |
| Testar ViewModel sem Android | Interface `Session` + `FakeSession`/`FakeUserDao`, e dispatcher injetado no `AuthRepository` |
| API pode estar fora do ar | `RateResult` com mensagens amigáveis, botão de tentar de novo e o resto da tela funcionando |

## 9. Limitações e próximos passos

- Login com Google e recuperação de senha por e-mail (exigem Firebase ou um backend).
- Fonte Manrope do Figma (hoje é usada a sans-serif do sistema).
- Gráficos por mês e orçamento por categoria.
- Usar a série do CDI e descontar imposto de renda para ter uma projeção mais realista.
