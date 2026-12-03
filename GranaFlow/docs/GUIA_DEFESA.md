# Guia para a defesa oral

Na defesa o professor escolhe uma linha aleatória e muda um requisito. Este guia mostra onde está cada coisa.

## Roteiro da demonstração (3 min)

1. Criar conta → cai no Fluxo, que começa vazio.
2. Botão + → registrar o Salário (receita) e o Supermercado (despesa) → o saldo e a categoria mudam na hora.
3. Botão + → Fatura do cartão marcada como **prevista** → aparece em "Próximo no fluxo", **sem** mudar o saldo.
4. Movimentos → buscar "super", filtrar Despesas, tocar no item e editar o valor.
5. Metas → Nova missão "Viagem" (R$ 3.000) → guardar R$ 1.800 → mostra 60%, sobe o XP e aparece o card da Selic.
6. Perfil → trocar o tema, exportar o CSV e sair.

## Linhas que costumam cair

| Onde | Linha | O que faz / o que quebra se tirar |
|---|---|---|
| `FinanceCalculator.balance` | `realized(list).sumOf { signed(it) }` | Soma as receitas e subtrai as despesas, ignorando as previstas. Sem o `realized`, uma conta futura já diminuiria o saldo |
| `Money.parse` | `BigDecimal(text).setScale(2, …)` | Converte o texto para centavos sem erro de arredondamento. Com `toDouble()`, 0,1 + 0,2 não daria 0,3 |
| `FinanceRepository.contribute` | `database.withTransaction { … }` | Atualiza a meta e cria a saída juntas. Sem ela, uma falha no meio deixaria a meta somada sem a movimentação |
| `HomeViewModel.state` | `combine(…).stateIn(viewModelScope, WhileSubscribed(5_000), …)` | Junta usuário e movimentações num estado só. O `stateIn` mantém o último valor e para de observar 5 s depois que a tela some |
| `flatMapLatest` | `session.userId.flatMapLatest { … }` | Quando o usuário muda, troca a consulta. Sem ele, outro usuário veria os dados do anterior |
| `Entities.kt` | `onDelete = ForeignKey.CASCADE` | Se o usuário for apagado, os dados dele vão junto. Sem isso, sobrariam registros órfãos ou daria erro de chave estrangeira |
| `HttpClientFactory` | `expectSuccess = true` | Faz erros HTTP (404, 503) virarem exceção. Sem ele, o app tentaria ler o corpo do erro como JSON |
| `HttpClientFactory` | `install(HttpTimeout)` | Sem ele, sem internet a tela poderia ficar carregando por muito tempo |
| `RateRepository` | `catch (e: CancellationException) { throw e }` | Deixa a corrotina ser cancelada quando a tela fecha. Se fosse "engolida", o cancelamento viraria uma mensagem de erro |
| `GranaNavHost` | `popUpTo(Routes.FLUXO) { saveState = true }` + `restoreState = true` | Evita empilhar telas ao trocar de aba e mantém a rolagem e os filtros de cada aba |
| `PasswordHasher.hash` | `PBKDF2WithHmacSHA256` + salt | A senha nunca é salva, só o hash. Sem o salt, senhas iguais teriam hashes iguais |
| Telas | `collectAsStateWithLifecycle()` | A tela observa o StateFlow e se redesenha. Sem isso, os dados não apareceriam atualizados |

## Mudanças de requisito: onde mexer

| "E se agora…" | Onde mexer |
|---|---|
| precisasse ordenar a lista por valor | `MovementsViewModel`: trocar `.sortedByDescending { it.dateMillis }` por `{ it.amountCents }`. Para o usuário escolher, criar um `MutableStateFlow` de ordenação e incluir no `combine` |
| tivesse uma nova categoria (Saúde) | `domain/Category.kt`: adicionar `SAUDE("Saúde", EXPENSE)` e o ícone no `when` de `Visuals.kt`. O Kotlin obriga a tratar o novo caso |
| a meta tivesse prazo | `GoalEntity`: novo campo `deadlineMillis`, subir a `version` do `AppDatabase` com uma `Migration`, e adicionar o campo no `GoalSheet` |
| usasse o CDI em vez da Selic | `BcbApi.SELIC_SERIES`: trocar a série (por exemplo 4389, CDI anualizado). O resto continua igual |
| filtrasse por categoria | `MovementFilter` ou um novo estado no `MovementsViewModel` e mais um `.filter { }` |
| o XP valesse o dobro | `FinanceCalculator.CENTS_PER_XP`: de 1_000 para 500 |
| os dados fossem para a nuvem | Criar outra implementação no `FinanceRepository`. As telas e os ViewModels não mudam, e essa é a vantagem das camadas |
