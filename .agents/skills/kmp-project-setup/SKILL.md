---
name: kmp-project-setup
description: |
  Estrutura inicial de projeto, configuração Gradle e integração de plataformas para aplicativos Kotlin Multiplatform + Compose Multiplatform (Android + iOS) — o baseline Forge Focus: um único módulo `:shared` com todas as camadas em pacotes, um host enxuto `:androidApp`, um host `iosApp` no Xcode, catálogo de versões, Room KMP, inicialização Koin por plataforma, regras `expect`/`actual`, `commonTest` e CI para iOS. Use esta skill ao criar um projeto KMP, editar arquivos Gradle de `shared` ou `androidApp`, adicionar um target Kotlin, escrever código `expect`/`actual`, configurar `Application`/`MainActivity` Android ou `iOSApp.swift`, inicializar Koin no iOS, executar testes KMP ou decidir onde um arquivo deve ficar. Esta skill explica ONDE os arquivos ficam e COMO as plataformas são integradas; as outras skills `android-*` definem COMO cada camada é escrita. Gatilhos incluem “novo projeto KMP”, “Kotlin Multiplatform”, “Compose Multiplatform”, “módulo compartilhado”, “commonMain”, “iosApp”, “expect/actual”, “platformModule”, “initKoin”, “build.gradle.kts”, “libs.versions.toml”, “executar no iOS” e “build do iOS”.
---

# Configuração de projeto KMP (baseline Forge Focus)

Esta skill conecta as skills de arquitetura (`android-module-structure`, `android-data-layer`, `android-presentation-mvi`, `android-navigation`, `android-di-koin`, `android-error-handling`, `android-compose-components` e `android-unit-testing`) a um projeto Kotlin Multiplatform. Essas skills usam nomes de módulos Gradle (`:core:domain`, `:feature:x:data`, `:app`). No baseline abaixo, as mesmas camadas e regras de dependência são mantidas, mas ficam como pacotes dentro de um único módulo `:shared`. Todo código que não é específico de plataforma é escrito uma vez em `commonMain` e executado em Android e iOS.

Os arquivos Gradle prontos para copiar estão em `assets/`; exemplos de pontos de entrada Kotlin/Swift estão em `references/kotlin-boilerplate.md`.

---

## Estrutura do projeto

```text
<raiz>/
├── settings.gradle.kts            ← inclui `:androidApp` e `:shared`
├── build.gradle.kts               ← plugins { ... apply false }
├── gradle.properties
├── gradle/libs.versions.toml      ← todas as versões ficam aqui
├── androidApp/                    ← host Android enxuto: Application, MainActivity, manifest e ícones
├── iosApp/                        ← host iOS enxuto: projeto Xcode e wrapper SwiftUI da UI Compose
├── shared/                        ← biblioteca KMP: todo o código do app
│   └── src/
│       ├── commonMain/            ← domínio, dados, apresentação, DI, tema e recursos (95%+ do código)
│       ├── androidMain/           ← actuals e código exclusivo de Android (manter pequeno)
│       ├── iosMain/               ← actuals e código exclusivo de iOS (manter pequeno) + MainViewController
│       ├── commonTest/            ← testes unitários compartilhados
│       ├── androidHostTest/       ← testes que precisam de classes Android (JVM host)
│       └── iosTest/
└── .github/workflows/ios-build.yml
```

## Vocabulário das skills → localização física

| Termo usado nas outras skills | No baseline KMP |
|---|---|
| `:core:domain` | `shared/src/commonMain/kotlin/<pkg>/core/domain/` |
| `:core:data` | `…/core/data/` (inclui o banco Room compartilhado em `core/data/local/{database,dao}`) |
| `:core:presentation` | `…/core/presentation/` (`UiText`, `ObserveAsEvents`, `DataError.toUiText()`) |
| `:core:design-system` | `…/core/designsystem/` (`theme/`, componentes compartilhados, `AppIcons`) |
| `:feature:<name>:domain` / `:data` / `:presentation` | `…/features/<name>/domain/`, `data/`, `presentation/` |
| `:app` (composition root) | `…/App.kt` + `…/di/AppModule.kt` em `commonMain`, mais os launchers em `:androidApp` e `iosApp` |
| `:build-logic` com plugins de convenção | Não é usado: um único `shared/build.gradle.kts` configura tudo (consulte “Crescimento para múltiplos módulos”) |
| `BuildConfig` | `BuildKonfig` |
| `R.string.*` / `R.drawable.*` | `Res.string.*` / `Res.drawable.*` (recursos Compose Multiplatform) |

Raiz do pacote: use o identificador reverso de DNS do app, por exemplo `com.example.myapp`. A pasta e o pacote devem corresponder em cada source set (`commonMain`, `androidMain`, `iosMain`).

### Organização de pacotes em `commonMain`

```text
kotlin/<pkg>/
├── App.kt                          ← composable raiz: tema + NavHost
├── di/
│   ├── AppModule.kt                ← initKoin(...)
│   └── PlatformModule.kt           ← expect val platformModule
├── core/
│   ├── domain/{model,usecase}      ← Result/Error/DataError também ficam aqui
│   ├── data/local/{database,dao,mapper}
│   ├── presentation/               ← UiText, ObserveAsEvents
│   ├── designsystem/{theme,components}
│   └── di/                         ← coreModule, databaseModule
└── features/<name>/
    ├── domain/                     ← modelos, interfaces de repositório/fonte de dados, erros e casos de uso
    ├── data/                       ← implementações, DTOs, entidades e mappers
    ├── di/                         ← <feature>DataModule, <feature>DomainModule, <feature>PresentationModule
    └── presentation/
        ├── navigation/             ← rotas @Serializable + NavGraphBuilder.<feature>Graph(...)
        ├── screens/                ← <Screen>Root + <Screen>Screen (no mesmo arquivo)
        ├── viewmodel/              ← <Screen>ViewModel, <Screen>State, <Screen>Action e <Screen>Event quando necessário
        ├── components/             ← composables da funcionalidade (private/internal)
        └── util/                   ← formatadores e helpers
composeResources/                   ← ao lado de kotlin/: drawable/, values/strings.xml, font/
```

As regras de dependência de **android-module-structure** continuam valendo, mas não são impostas na compilação neste baseline; confira-as em revisão: `domain` não importa `data` nem `presentation`, e um pacote de funcionalidade não importa o pacote de outra funcionalidade.

---

## Configuração Gradle

Copie os arquivos de `assets/` e substitua `{{PACKAGE}}` (por exemplo, `com.example.myapp`) e `{{APP_NAME}}` (por exemplo, `MyApp`):

| Asset | Destino |
|---|---|
| `settings.gradle.kts` | `settings.gradle.kts` |
| `root.build.gradle.kts` | `build.gradle.kts` |
| `libs.versions.toml` | `gradle/libs.versions.toml` |
| `shared.build.gradle.kts` | `shared/build.gradle.kts` |
| `androidApp.build.gradle.kts` | `androidApp/build.gradle.kts` |
| `AndroidManifest.xml` | `androidApp/src/main/AndroidManifest.xml` |
| `gradle.properties` | `gradle.properties` |
| `Config.xcconfig`, `Info.plist` | `iosApp/Configuration/Config.xcconfig`, `iosApp/iosApp/Info.plist` |
| `ios-build.yml` | `.github/workflows/ios-build.yml` (CI opcional para simulador iOS) |

Gere o wrapper com `gradle wrapper --gradle-version 9.1.0`. O catálogo contém o conjunto de versões definido para este baseline; Kotlin, KSP, Compose Multiplatform, Room e Mokkery têm compatibilidade acoplada. Preserve as versões definidas no catálogo e não as atualize de forma isolada.

Pontos que costumam causar erro:

- **Target Android da biblioteca** — `:shared` usa `com.android.kotlin.multiplatform.library`. O target Android é configurado dentro de `kotlin { android { … } }` (namespace, `compileSdk`, `minSdk`, `androidResources { enable = true }`, `withHostTest`). Não há bloco Android no nível superior de `:shared`; o source set de testes Android é `androidHostTest`, não `test`.
- **`:androidApp`** é um módulo comum `com.android.application` que depende apenas de `implementation(project(":shared"))`, `activity-compose` e `koin-android`.
- **KSP por target** — o compilador Room é adicionado com `add("kspAndroid", …)`, `add("kspIosArm64", …)` e `add("kspIosSimulatorArm64", …)`. Um `ksp(…)` simples não configura o KSP corretamente em KMP.
- **Opt-in centralizado** — use `languageSettings.optIn("kotlin.time.ExperimentalTime")` em `sourceSets.all`, em vez de espalhar `@OptIn` para `kotlin.time.Clock`/`Instant`.
- **Recursos Compose** — `shared/src/commonMain/composeResources/…` gera `Res` em um pacote derivado do projeto raiz e do módulo (por exemplo, `myapp.shared.generated.resources`). Fixe-o com `compose { resources { packageOfResClass = "…" } }` se precisar de um import estável.
- **`gradle.properties`** — as linhas `kotlin.native.cacheKind.* = none` contornaram uma falha de build nativo iOS no Forge Focus; mantenha-as até confirmar que builds iOS funcionam sem elas. O cache de configuração e o cache de build estão ativados.
- **Adicionar uma biblioteca** — adicione versão e alias a `libs.versions.toml`, depois declare a dependência no source set correto (`commonMain`, salvo quando for específica de plataforma). Os engines Ktor são por plataforma: `ktor-client-okhttp` em `androidMain` e `ktor-client-darwin` em `iosMain`.

---

## Pontos de entrada

Os hosts de plataforma são shells enxutos: não contêm lógica de negócio nem UI além da chamada a `App()`.

- **Android** — uma subclasse de `Application` chama `initKoin { androidContext(this@…) }`; `MainActivity` chama `enableEdgeToEdge()` e `setContent { App() }`. O manifest aponta `android:name` para a classe `Application`. Nomeie-a `<AppName>Application`, e não `App`, para evitar conflito com o composable `App()` compartilhado no mesmo pacote.
- **iOS** — `iOSApp.swift` chama `AppModuleKt.doInitKoin()` em `init()`; `ContentView` envolve `MainViewControllerKt.MainViewController()` em `UIViewControllerRepresentable`; e `MainViewController()` em `iosMain` é `ComposeUIViewController { App() }`. `Info.plist` define `CADisableMinimumFrameDurationOnPhone` como `true` para permitir que Compose renderize a 120 Hz.
  - Kotlin/Native renomeia uma função de nível superior cujo nome começa com `init` para `doInit…`; por isso, `fun initKoin(...)` em `AppModule.kt` é chamada do Swift como `AppModuleKt.doInitKoin()`. Swift não usa argumentos padrão Kotlin; mantenha uma sobrecarga sem argumentos junto da que recebe a lambda `KoinAppDeclaration`.
  - O projeto Xcode precisa de uma fase *Run Script* que execute `./gradlew :shared:embedAndSignAppleFrameworkForXcode` a partir da raiz do repositório. Para obter um `iosApp.xcodeproj` correto, gere-o pelo assistente Kotlin Multiplatform (`kmp.jetbrains.com`) e mantenha `Config.xcconfig` de `assets/`.
- **Código compartilhado** — `App()` (tema + `NavHost`) e `initKoin(...)` ficam em `commonMain`; consulte `references/kotlin-boilerplate.md`.

---

## `expect` / `actual`

Use-os o mínimo possível. Prefira uma **interface em `commonMain` + binding Koin no módulo da plataforma** a `expect class`. O baseline precisa de `expect`/`actual` em apenas três pontos:

| O quê | Por que varia por plataforma |
|---|---|
| `expect val platformModule: Module` | fornece o `RoomDatabase.Builder` (local do arquivo do banco) e outras dependências de plataforma; consulte **android-data-layer** → *Room on KMP* |
| `expect fun rememberAppColorScheme(darkTheme, dynamicColor)` | cor dinâmica só existe no Android 12+ |
| `expect object <AppDatabase>Constructor : RoomDatabaseConstructor<…>` | não requer `actual` escrito à mão: o KSP do Room gera a implementação (por isso, `@Suppress("KotlinNoActualForExpect")`) |

Arquivos: `Thing.kt` (`expect`) em `commonMain`, `Thing.android.kt` em `androidMain` e `Thing.ios.kt` em `iosMain`, todos no mesmo pacote.

---

## Testes

- Testes unitários vão em `shared/src/commonTest` para serem executados nos targets configurados. Use `kotlin.test` + AssertK + Turbine + `kotlinx-coroutines-test` (consulte **android-unit-testing**). Fakes ficam em `commonTest`, junto aos testes.
- Use `androidHostTest` somente para testes que precisam de classes Android; reserve `iosTest` para comportamentos específicos de iOS.
- Execute tudo com `./gradlew :shared:allTests`. Para um target: `./gradlew :shared:iosSimulatorArm64Test`. Para montar o app: `./gradlew :androidApp:assembleDebug`.

---

## CI para iOS

`assets/ios-build.yml` compila o app para o simulador iOS em um runner macOS (sem certificados, `CODE_SIGNING_ALLOWED=NO`) e publica um `.app` compactado. O workflow escolhe a versão mais nova do Xcode instalada porque versões recentes de Kotlin/Compose precisam de um linker recente.

---

## Regras práticas de KMP

- **Não use imports JVM/Android em `commonMain`**: não use `java.*`, `android.*`, `System.currentTimeMillis()`, `String.format` ou `UUID` de Java. Prefira `kotlin.time.Clock`/`Instant`, `kotlinx-datetime` e templates de string Kotlin.
- `Dispatchers.IO` em código comum exige `import kotlinx.coroutines.IO`.
- Recursos e strings vêm de `Res.*`, nunca de `R.*`; segredos vêm de `BuildKonfig`, nunca de `BuildConfig`.
- Entidades Room devem usar colunas primitivas (`Long`, `String`, `Int`, `Boolean`, `Float`): armazene enums como `String` e datas como `Long`, e converta no mapper. Outros tipos (`Set<Int>`, `Instant` etc.) precisam de `@TypeConverter`.
- Chame `initKoin` exatamente uma vez por processo: em `Application.onCreate` no Android e em `iOSApp.init` no iOS.
- Previews em `commonMain` usam `androidx.compose.ui.tooling.preview.Preview` (dependência `compose-uiToolingPreview`); consulte **android-compose-components** para previews de tema escuro e escala de fonte sem parâmetros exclusivos do Android.

---

## Crescimento para múltiplos módulos

Quando `:shared` ficar grande demais ou o tempo de build aumentar, divida uma parte por vez, seguindo os limites de pacote existentes: `core/domain` → `:core:domain`, depois `core/data` e `features/<name>/…`, cada um como módulo KMP próprio. Nesse momento, introduza os plugins de convenção `:build-logic` descritos em **android-module-structure** (`domain-module`, `android-feature` → uma convenção de biblioteca KMP, `compose`, `koin`, `room` etc.) para manter os arquivos Gradle de cada módulo curtos. `:androidApp` e `iosApp` passam a depender de um módulo agregador pequeno (ou de todos os módulos) que exporta o framework `Shared`.

---

## Checklist: criar um projeto KMP

- [ ] Copiar os arquivos de build de `assets/`, substituir `{{PACKAGE}}` / `{{APP_NAME}}` e gerar o wrapper Gradle.
- [ ] Criar a estrutura de pacotes acima em `shared/src/commonMain/kotlin/<pkg>/`.
- [ ] Adicionar `core/domain` com Result/Error/DataError (**android-error-handling**), `core/presentation` com `UiText`/`ObserveAsEvents` (**android-presentation-mvi**) e `core/designsystem/theme` (**android-compose-components**).
- [ ] Adicionar `platformModule` (expect + actuals Android/iOS), `databaseModule` e `initKoin` (**android-di-koin**, **android-data-layer**).
- [ ] Adicionar `App()` com `NavHost` (**android-navigation**) e `MainViewController` em `iosMain`.
- [ ] Configurar o host Android (`<AppName>Application`, `MainActivity` e manifest) e o host iOS (`iOSApp.swift`, `ContentView.swift` e fase Run Script do Xcode).
- [ ] Confirmar `./gradlew :shared:allTests`, `./gradlew :androidApp:assembleDebug` e o build do simulador iOS (localmente ou no CI).

## Checklist: adicionar uma funcionalidade KMP

- [ ] Criar pacotes `features/<name>/{domain,data,di,presentation}` (não módulos Gradle).
- [ ] Seguir **android-data-layer**, **android-presentation-mvi**, **android-navigation** e **android-di-koin** para o conteúdo.
- [ ] Registrar `<name>DataModule`, `<name>DomainModule` (se houver casos de uso) e `<name>PresentationModule` em `initKoin`.
- [ ] Adicionar o grafo da funcionalidade ao `NavHost` em `App()`.
- [ ] Adicionar testes em `shared/src/commonTest/kotlin/<pkg>/features/<name>/…`.
