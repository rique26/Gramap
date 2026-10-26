# Skills de arquitetura Android e KMP para Agentes

Esta coleção reúne orientações de arquitetura para desenvolvimento Android e Kotlin Multiplatform. Ela segue o baseline **Forge Focus** (Kotlin + Compose Multiplatform, Android + iOS e um único módulo `:shared`): preserva os padrões MVI, Koin, `Result`/`DataError`, Room e navegação tipada. A skill **kmp-project-setup** descreve as partes específicas de KMP, como Gradle, pontos de entrada, `expect`/`actual` e iOS.

## Uso das skills

Cada skill está em sua própria pasta e contém um arquivo `SKILL.md`; algumas também incluem `assets/` ou `references/`. Este repositório as mantém em `.agents/skills/`. Para usá-las em outro ambiente, copie as pastas para o diretório de skills reconhecido pelo Agente escolhido. O mecanismo de descoberta e a instalação dependem do ambiente.

```text
.agents/skills/
├── android-data-layer/
│   └── SKILL.md
├── android-di-koin/
│   └── SKILL.md
├── android-module-structure/
│   └── SKILL.md
├── android-navigation/
│   └── SKILL.md
├── android-presentation-mvi/
│   └── SKILL.md
├── android-error-handling/
│   └── SKILL.md
├── android-compose-components/
│   └── SKILL.md
├── android-unit-testing/
│   └── SKILL.md
├── kmp-project-setup/          ← baseline KMP, templates Gradle e integração com plataformas
│   ├── SKILL.md
│   ├── assets/
│   └── references/
└── pr-quiz/                    ← skill não relacionada a KMP
    ├── SKILL.md
    ├── assets/
    └── scripts/
```

## Skills incluídas

### android-module-structure

Define a estrutura do projeto: organização por funcionalidades e camadas, plugins de convenção Gradle, catálogos de versões e regras de dependência.

### android-data-layer

Descreve repositórios e fontes de dados, DTOs, entidades e DAOs Room, configuração do Ktor `HttpClient`, chamadas seguras, armazenamento de tokens e estratégias offline-first. Também referencia os tipos compartilhados `Result` e `DataError`.

### android-presentation-mvi

Define a camada de apresentação MVI: um único tipo `State`, ações `Action`, efeitos pontuais opcionais `Event` via `Channel`, ViewModels, divisão Root/Screen, mapeamento de erros com `UiText` e restauração com `SavedStateHandle`.

### android-navigation

Apresenta navegação Compose tipada com rotas `@Serializable`, um grafo por funcionalidade, callbacks para navegação entre funcionalidades e composição no `:app`.

### android-di-koin

Reúne as convenções de injeção de dependências com Koin: módulos por camada da funcionalidade, escopos `single`/`viewModel`/`factory`, composição em `:app` e injeção de ViewModels com `koinViewModel()`.

### android-error-handling

Define o `Result<D, E>` tipado, `DataError`, extensões `onSuccess`/`onFailure`/`map`, helpers seguros para Ktor e mapeamento de erros para `UiText`.

### android-compose-components

Descreve padrões para composables que não são telas: desenho de parâmetros, estado local, `IconButton`, objeto de ícones do projeto, cores do tema, base Material 3 para componentes do design system e previews por estado.

### kmp-project-setup

Apresenta o esqueleto Kotlin Multiplatform: módulo `:shared` com pacotes por camada, hosts `:androidApp` e `iosApp`, catálogo de versões e templates Gradle em `assets/`, pontos de entrada Android/iOS, inicialização Koin por plataforma, regras `expect`/`actual`, `commonTest` e CI para iOS. Mapeia os módulos citados pelas outras skills para a estrutura KMP.

### android-unit-testing

Descreve estratégia e ferramentas de teste para ViewModels, validadores, mappers, casos de uso e lógica pura. Em KMP, usa `kotlin.test`, AssertK e Turbine em `commonTest`; JUnit 5 fica restrito a source sets JVM/Android. Também cobre `UnconfinedTestDispatcher`, repositórios fake, testes de `SavedStateHandle` e testes de UI Compose.

### pr-quiz

Skill separada para incluir um quiz de múltipla escolha em uma pull request do GitHub e configurar a verificação correspondente.

## Como um Agente usa as skills

Quando um Agente compatível com skills recebe uma tarefa, ele pode identificar as instruções relevantes e segui-las. Mais de uma skill pode se aplicar ao mesmo pedido: por exemplo, criar uma funcionalidade pode envolver estrutura de módulos, camada de dados, apresentação MVI, navegação, injeção de dependências e testes.

Não é necessário citar o nome de uma skill se o ambiente já as descobre automaticamente. Descreva o que precisa ser feito e confirme no ambiente escolhido se as skills estão carregadas.
