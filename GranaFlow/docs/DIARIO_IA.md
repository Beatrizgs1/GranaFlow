# Diário de IA — GranaFlow

Programação Mobile · Prof. Msc. Marnes Cassule · UNASP-SP · 2026/2
Autora: Beatriz Goncalves

> As entradas 1 a 5 registram as sessões com o Microsoft Copilot na reta final do trabalho. As entradas anteriores do semestre devem ser copiadas para a seção "Entradas anteriores", no modelo da disciplina.

## Ferramentas usadas

| Ferramenta | Para quê |
|---|---|
| Microsoft Copilot (chat) | Análise das telas do Figma, planejamento, geração do código, testes e documentação |
| Figma Make | Protótipo visual, fonte de verdade do design |
| Android Studio | Compilação, execução, testes e geração do APK/AAB |
| GitHub | Repositório e histórico de commits |

## Entradas anteriores do semestre

(colar aqui as entradas desde 19/08)

---

## Entrada 1 — Análise do Figma

**Data:** 01/12/2026
**Prompt (resumo):** pedi que a IA agisse como engenheira Android sênior, analisasse o protótipo GranaFlow no Figma e apresentasse o inventário de telas, a identidade visual, o fluxo de navegação, as funcionalidades e o plano técnico, sem escrever código.
**O que a IA fez:** não conseguiu abrir o link do Figma porque ele pede login. Usou o banner do projeto, que estava no meu OneDrive, para fazer uma análise preliminar e pediu os prints das telas.
**O que eu fiz:** conferi a análise e separei os prints.
**Aprendizado:** a IA não acessa tudo sozinha. Foi preciso entregar o material visual.

## Entrada 2 — Inventário com os prints

**Data:** 01/12/2026
**Prompt (resumo):** enviei os prints de Fluxo, Movimentos, Metas e Perfil.
**O que a IA fez:** descreveu cada tela e componente e **conferiu as contas do protótipo**. O fluxo de junho dá R$ 5.850,40, as metas ficam em 60%, 53% e 56% e o total guardado é R$ 9.800. Também apontou que a soma das categorias da Home não bate com o saldo. Propôs regras para o "+8,4%", o "18% mais saudável" e o XP.
**O que eu fiz:** validei que as telas eram só essas.
**Aprendizado:** os números do protótipo viraram casos de teste.

## Entrada 3 — Tela de login

**Data:** 01/12/2026
**Prompt (resumo):** enviei o print da tela de Login.
**O que a IA fez:** adicionou a tela ao inventário e mostrou três opções de autenticação (Firebase, local ou backend próprio).
**Decisão minha:** manter simples. A autenticação é local, com o usuário salvo no Room e a senha em hash.

## Entrada 4 — Geração do projeto

**Data:** 01/12/2026
**Prompt (resumo):** "faça de uma mais simples e funcional, existem apenas essas telas, siga igual no Figma, pode gerar o arquivo pronto apenas para eu abrir no Android Studio, não adicione comentários".
**O que a IA fez:** gerou o projeto completo com MVVM, Room, Navigation Compose, as 5 telas, o Design System e um teste unitário. Nessa versão ela tirou o Ktor por não existir uma tela do Figma que usasse API.
**Problema encontrado:** o enunciado do trabalho exige API com Ktor (0,6 ponto), um relatório técnico e este diário.

## Entrada 5 — Ajuste ao enunciado do trabalho final

**Data:** 02/12/2026
**Prompt (resumo):** "siga todas as instruções", referindo-se ao prompt original e ao documento `Trabalho_Final_Proposta_v2.docx`.
**O que a IA fez:**
- Adicionou o **Ktor**: `HttpClientFactory` (timeouts e JSON), `BcbApi` (Selic do Banco Central), `SelicDto`, `RateRepository` (tratamento de erros) e o card da Selic na tela Metas, com carregando, erro e botão de tentar de novo.
- Criou a interface `Session` e injetou o dispatcher no `AuthRepository` para permitir testar o ViewModel.
- Adicionou os testes `AuthViewModelTest`, `RateRepositoryTest` (MockEngine) e `DatabaseTest` (Room em memória), e ampliou o `FinanceCalculatorTest`.
- Configurou a assinatura de release lendo `keystore.properties`, que fica fora do Git, além do R8 e do ícone de 512 px.
- Escreveu o README, o relatório técnico, este diário e o guia para a defesa.
**Limitação declarada pela IA:** o ambiente dela não tinha Android SDK nem Gradle, então **o código não foi compilado nem testado por ela**.

---

## Verificação feita por mim (preencher)

| Item | Resultado |
|---|---|
| Sincronização do Gradle | |
| App rodou no emulador/celular | |
| `./gradlew test` | |
| `./gradlew connectedAndroidTest` | |
| Erros encontrados e como corrigi | |
| APK/AAB assinado gerado | |

## O que eu revisei e entendi

(Escrever com as próprias palavras: quais arquivos li com atenção, o que mudei e o que aprendi. Exemplos: por que o dinheiro é guardado em centavos, como o `StateFlow` atualiza a tela sozinho e por que o `withTransaction` é usado ao guardar dinheiro na missão.)

## Reflexão

A IA acelerou muito a parte repetitiva: telas, componentes e configuração. As decisões continuaram sendo minhas: escolher o escopo, manter o login local, usar a API do Banco Central e conferir se as contas batiam com o protótipo. A IA também errou na primeira versão, quando tirou o Ktor, que é obrigatório. Por isso não basta aceitar o código: é preciso conferir com o enunciado.
