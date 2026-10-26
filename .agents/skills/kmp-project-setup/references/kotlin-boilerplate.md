# KMP boilerplate (entry points, DI bootstrap, theme)

Replace `{{PACKAGE}}` with the app package (e.g. `com.example.myapp`) and `{{APP_NAME}}` with the app name. Room's `platformModule` actuals are in **android-data-layer** → *Room on KMP*.

## Shared (`shared/src/commonMain/kotlin/<pkg>/`)

### `App.kt`

```kotlin
package {{PACKAGE}}

@Composable
fun App() {
    AppTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = NoteListRoute,       // first feature's start route
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            notesGraph(navController = navController)
            // one <feature>Graph(...) per feature; cross-feature callbacks are wired here
        }
    }
}
```

### `di/AppModule.kt`

```kotlin
package {{PACKAGE}}.di

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(
            platformModule,
            // core
            databaseModule,
            // features
            notesDataModule,
            notesDomainModule,
            notesPresentationModule
        )
    }
}

// Swift can't use default arguments. Kotlin/Native exposes this to Swift as
// `AppModuleKt.doInitKoin()` (names starting with `init` get a `do` prefix).
fun initKoin() = initKoin {}
```

### `di/PlatformModule.kt`

```kotlin
package {{PACKAGE}}.di

expect val platformModule: Module
```

### `core/designsystem/theme/Theme.kt`

```kotlin
package {{PACKAGE}}.core.designsystem.theme

@Composable
expect fun rememberAppColorScheme(
    darkTheme: Boolean,
    dynamicColor: Boolean
): ColorScheme

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,   // Android 12+ only; ignored elsewhere
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = rememberAppColorScheme(darkTheme, dynamicColor),
        typography = Typography,
        content = content
    )
}
```

`DarkColorScheme`, `LightColorScheme` (`darkColorScheme(...)` / `lightColorScheme(...)`) and `Typography` live next to it in `Color.kt` / `Type.kt`.

## Android (`shared/src/androidMain/kotlin/<pkg>/`)

### `core/designsystem/theme/Theme.android.kt`

```kotlin
@Composable
actual fun rememberAppColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme =
    when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
```

## iOS (`shared/src/iosMain/kotlin/<pkg>/`)

### `core/designsystem/theme/Theme.ios.kt`

```kotlin
@Composable
actual fun rememberAppColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme =
    if (darkTheme) DarkColorScheme else LightColorScheme
```

### `MainViewController.kt`

```kotlin
package {{PACKAGE}}

fun MainViewController() = ComposeUIViewController { App() }
```

## `:androidApp` (`androidApp/src/main/kotlin/<pkg>/`)

### `{{APP_NAME}}Application.kt`

```kotlin
package {{PACKAGE}}

class {{APP_NAME}}Application : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@{{APP_NAME}}Application)
        }
    }
}
```

### `MainActivity.kt`

```kotlin
package {{PACKAGE}}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
```

`strings.xml` in `androidApp/src/main/res/values/` only needs `app_name` (the launcher label); every other string lives in `shared/src/commonMain/composeResources/values/strings.xml`.

## `iosApp/iosApp/`

### `iOSApp.swift`

```swift
import SwiftUI
import Shared

@main
struct iOSApp: App {

    init() {
        AppModuleKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

### `ContentView.swift`

```swift
import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
```

### Xcode run-script build phase (before "Compile Sources")

```sh
if [ "YES" = "$OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" ]; then
  echo "Skipping Gradle build task invocation due to OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED environment variable set to \"YES\""
  exit 0
fi
cd "$SRCROOT/.."
./gradlew :shared:embedAndSignAppleFrameworkForXcode
```
