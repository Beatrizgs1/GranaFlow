# GranaFlow

Integrantes

Ana Luisa
Beatriz Gonçalves
Julia Souza
Thiago Lima
Renan Santos
Rafael Maximo

Seu dinheiro em movimento, com clareza.

O GranaFlow é um aplicativo Android nativo de gestão financeira pessoal. Ele mostra o caminho do dinheiro como uma história: saldo e categorias conectados, uma linha do tempo das movimentações e metas tratadas como missões. O visual segue o protótipo feito no Figma Make.

Trabalho final de Programação Mobile · Prof. Msc. Marnes Cassule · UNASP-SP · 2026/2
Autora: Beatriz Goncalves

## Funcionalidades

| Tela | O que faz |
|---|---|
| Login | Entrar, criar conta, mostrar/esconder senha e redefinir senha |
| Fluxo | Saldo atual (com opção de esconder), variação no mês, gastos por categoria, sinal do mês, próximo lançamento previsto e botão + para registrar receitas e despesas |
| Movimentos | Linha do tempo do mês, busca por nome ou categoria, filtros Todos/Despesas/Receitas, troca de mês, edição e exclusão |
| Metas | Missões com barra de progresso, nível e XP, guardar dinheiro na missão e taxa Selic atual do Banco Central com estimativa de rendimento |
| Perfil | Foto, nome, estatísticas, conquistas, tema claro/escuro, troca de senha, exportação do histórico em CSV, ajuda, sobre e sair |

## Tecnologias

- Kotlin 2.1 e Jetpack Compose com Material Design 3
- Navigation Compose com barra de navegação inferior
- MVVM com ViewModel, StateFlow e Kotlin Coroutines
- Room (banco de dados local)
- Ktor Client com kotlinx.serialization (API de dados abertos do Banco Central)
- Injeção de dependência manual (AppContainer)
- JUnit, kotlinx-coroutines-test, Ktor MockEngine e testes instrumentados do Room

## Requisitos

- Android Studio Ladybug (2024.2) ou mais recente
- JDK 17 (já vem com o Android Studio)
- Celular ou emulador com Android 8.0 (API 26) ou superior
- Internet apenas para consultar a taxa Selic. O resto do app funciona offline.

## Estrutura

```
app/src/main/java/br/edu/unasp/granaflow/
├── core/              dinheiro, datas, validações, senha e sessão
├── data/
│   ├── local/         entidades, DAOs e banco Room
│   ├── remote/        cliente Ktor, API do Banco Central e DTO
│   └── repository/    AuthRepository, FinanceRepository e RateRepository
├── di/                AppContainer (cria e entrega as dependências)
├── domain/            categorias, cálculos financeiros e conquistas
├── navigation/        rotas, NavHost e barra inferior
├── presentation/      telas (Compose) e ViewModels
│   ├── auth/  home/  movements/  goals/  profile/  components/
└── ui/theme/          Color, Type, Shape e Theme
```

## Como executar

1. Clone o repositório ou descompacte o projeto.
2. No Android Studio, abra a pasta `GranaFlow` em **File > Open**.
3. Espere o Gradle sincronizar.
4. Escolha um emulador ou celular e clique em **Run**.
5. Na tela de login, toque em **Criar conta** para cadastrar o primeiro usuário.

## Testes

| Tipo | Arquivo | Como rodar |
|---|---|---|
| Regras financeiras | `app/src/test/.../FinanceCalculatorTest.kt` | `./gradlew test` |
| ViewModel de login | `app/src/test/.../AuthViewModelTest.kt` | `./gradlew test` |
| API com Ktor (simulada com MockEngine) | `app/src/test/.../RateRepositoryTest.kt` | `./gradlew test` |
| Banco Room | `app/src/androidTest/.../DatabaseTest.kt` | `./gradlew connectedAndroidTest` (precisa de emulador aberto) |

O jeito mais simples é pelo Android Studio: botão direito na pasta `test` (ou `androidTest`) e **Run Tests**. O projeto não traz os scripts `gradlew`. O Android Studio sincroniza sem eles, mas, para usar os comandos `./gradlew` no terminal, é preciso gerar os scripts antes com `gradle wrapper` (exige o Gradle instalado). Sem eles, use os botões do Android Studio.

## Gerar o APK/AAB assinado

1. **Build > Generate Signed App Bundle / APK**.
2. Escolha **Android App Bundle** (para a Play Store) ou **APK** (para instalar direto).
3. Clique em **Create new...** para criar o keystore. Guarde o arquivo `.jks` e as senhas em local seguro e **nunca** envie para o GitHub.
4. Escolha a variante **release** e clique em **Create**.
5. O arquivo sai em `app/release/`.

Para assinar pela linha de comando, copie `keystore.properties.example` para `keystore.properties`, preencha com os dados reais e rode `./gradlew bundleRelease`. Esse arquivo já está no `.gitignore`.

Ícone em alta resolução (512 × 512) para a loja: `store/ic_launcher_512.png`.

## API externa

Taxa Selic meta (série 432) do SGS, do Banco Central do Brasil:
`https://api.bcb.gov.br/dados/serie/bcdata.sgs.432/dados/ultimos/1?formato=json`

É gratuita e não precisa de chave, então não há nenhuma credencial no código.

## Capturas de tela

Adicione aqui os prints do app rodando:

| Login | Fluxo | Movimentos | Metas | Perfil |
|---|---|---|---|---|
| `docs/prints/login.png` | `docs/prints/fluxo.png` | `docs/prints/movimentos.png` | `docs/prints/metas.png` | `docs/prints/perfil.png` |

## Documentação

- [Relatório técnico](docs/RELATORIO_TECNICO.md)
- [Diário de IA](docs/DIARIO_IA.md)
- [Guia para a defesa](docs/GUIA_DEFESA.md)
