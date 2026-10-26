# Adaptação das skills para o Forge Focus (KMP)

Princípio: **a skill vence** quando não quebra no KMP (MVI > MVVM, `Result<D,E>` > `kotlin.Result`, sem sufixo `Impl`, fakes > mocks, `UiText`, previews por estado, etc.). O texto original foi mantido; só entrou o que o ambiente KMP exige.

## Nova skill
- **`kmp-project-setup`** — esqueleto KMP (um módulo `:shared` com as camadas como pacotes + `:androidApp` + `iosApp`), tabela "vocabulário das skills → pasta real", Gradle (`assets/`: catálogo de versões, build do `shared` e do `androidApp`, `gradle.properties`, manifest, xcconfig, CI do iOS), entry points Android/iOS (`references/kotlin-boilerplate.md`), regras de `expect/actual`, `initKoin`/`doInitKoin()`, testes em `commonTest`.

## Edições pontuais (nada foi reescrito)
| Skill | O que mudou |
|---|---|
| android-module-structure | Seção "KMP Baseline" (módulos viram pacotes; regras de dependência mantidas); nota nos convention plugins; linhas da tabela de libs (Room KMP, Navigation JetBrains, Coil 3, WorkManager Android-only, kotlin.test, kotlin.time) |
| android-data-layer | **Use cases** (classe concreta, sem `Impl`, retornam `Result<D,E>`); seção **Room on KMP** (expect/actual, `BundledSQLiteDriver`, builder por plataforma, KSP por target, migrations com `SQLiteConnection`); `Flow` para consultas observáveis; engines do Ktor por plataforma |
| android-presentation-mvi | `UiText` com `Res.string` (CMP); `ObserveAsEvents` implementado; seção **State derived from a Flow** (padrão MVI para dados do Room — substitui os vários `StateFlow` do MVVM); nota de `SavedStateHandle` no KMP |
| android-error-handling | `R.string` → `Res.string`; `BuildConfig` → `BuildKonfig`; notas de `UnresolvedAddressException`/Darwin e `SQLiteException` |
| android-di-koin | Módulo de domínio (use cases com `factoryOf`); seção **Assembly on KMP** (`initKoin`, `androidContext`, deps `koin-compose-viewmodel`) |
| android-navigation | Nota KMP (artefato JetBrains, plugin de serialization, `NavHost` em `App()`) |
| android-unit-testing | Nota KMP (`commonTest`, `kotlin.test` + AssertK, sem JUnit5/`@ParameterizedTest`), `@BeforeTest/@AfterTest`, Mokkery em vez de MockK; **exemplo de evento corrigido** (antes mostrava `NavigateToDetail`, que contradiz a regra da skill de MVI) |
| android-compose-components | Previews dark via `darkTheme = true` (em vez de `UI_MODE_NIGHT_YES`, que é só Android), font-scale via `LocalDensity`, strings via `Res.string` no KMP |
| README.md | Lista real das skills + nota KMP |
| pr-quiz | **Não alterada** |

## O que o Forge Focus faz diferente e as skills passam a corrigir (ao gerar projetos novos)
MVVM com vários flows e `SharedFlow` → MVI (State/Action/Event opcional) · `kotlin.Result` + `runCatching` + mensagens String → `Result<D,E>` tipado + `UiText` · use cases `Interface + Impl` → classe concreta · repositório com 1 fonte → data source (`Room…DataSource`) · cores/strings hardcoded → tema/`Res.string` · `collectAsState` → `collectAsStateWithLifecycle` · Mokkery como padrão → fakes.

## Referenciadas pelas skills mas que NÃO estavam no zip
`android-background`, `android-compose-architecture`, `compose-adaptive-layouts`, `figma-to-android-vector`, `kotlin-mutation-testing`, `android-integration-testing`, `android-ui-testing`.

## Não verificado
Sem rede no ambiente de trabalho, nada foi compilado: os trechos de Gradle vêm do Forge Focus (que compila), mas os trechos novos (Room KMP, `UiText`, `ObserveAsEvents`, previews) precisam de um primeiro build real.

## Revisão de documentação (2026-10-26)

- README reescrito em pt-BR com instruções neutras para Agentes; os nomes de skills, pastas e assets continuam iguais.
- Instruções da `pr-quiz` traduzidas e caminho do script tornado relativo à raiz do repositório; argumentos e lógica do quiz permanecem iguais.
- Front matter das nove skills Android/KMP e inventário de arquivos conferidos. As referências ausentes correspondem às sete dependências externas listadas acima; as referências locais resolvem para skills existentes.
- Regras de MVI, Clean Architecture, Koin, Compose Root/Screen e source sets comparadas entre as skills; não foi necessária alteração dessas regras.
- O diagrama de pacotes KMP agora marca o arquivo `Event` como condicional, de acordo com a regra MVI que só define efeitos pontuais quando a tela precisa deles.
- Nenhuma versão de biblioteca foi alterada. Room `2.7.0-alpha13` e SQLite `2.5.0-alpha13` permanecem conforme a catalog definida. A revisão usou também as notas de lançamento da linha Room 2.7, pois o guia KMP atual descreve Room 3.
- As notas oficiais de [Room 2.7](https://developer.android.com/jetpack/androidx/releases/room) confirmam suporte KMP e KSP2 na versão `2.7.0-alpha13`; as notas de [SQLite 2.5](https://developer.android.com/jetpack/androidx/releases/sqlite) confirmam os APIs do `BundledSQLiteDriver` usados pelo baseline. O `commonMain` usa `Flow` em consultas observáveis e `suspend` em operações de uma vez, conforme as regras de DAO KMP.
- Foi feita revisão estática; não foi executada compilação Gradle nem suíte de testes nesta mudança documental.
