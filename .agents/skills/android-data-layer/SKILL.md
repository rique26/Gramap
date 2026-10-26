---
name: android-data-layer
description: |
  Data layer patterns for Android/KMP - data sources, repositories, DTOs, mappers, Room entities, Ktor HttpClient, safe call helpers, token storage, and offline-first. Use this skill whenever writing or reviewing a data source or repository, creating DTOs or Room entities, writing mappers, setting up the Ktor HttpClient, handling network errors, or implementing token refresh. Trigger on phrases like "create a repository", "create a data source", "add a DAO", "Ktor client", "write a mapper", "DTO", "Room entity", "network call", "token storage", or "offline-first".
---
 
# Android / KMP Data Layer
 
## Error Handling

This skill uses `Result<T, E>`, `DataError`, and the extension helpers defined in the **android-error-handling** skill. Refer to that skill for the full `Result` wrapper, `DataError` sealed interface, and `map`/`onSuccess`/`onFailure`/`asEmptyResult` extensions.

---

## Data Source vs Repository

- **Data source** — accesses a single data source (local DB, remote API, file system). Most classes in the data layer are data sources.
- **Repository** — combines multiple data sources (e.g., a remote API + a local DB for offline-first). Only use the term "repository" when the class genuinely coordinates multiple sources.

```kotlin
// Single source → data source
interface NoteLocalDataSource {
    suspend fun getNotes(): Result<List<Note>, DataError.Local>
    suspend fun insertNote(note: Note): EmptyResult<DataError.Local>
}

interface NoteRemoteDataSource {
    suspend fun fetchNotes(): Result<List<Note>, DataError.Network>
}

// Multiple sources → repository
interface NoteRepository {
    suspend fun getNotes(): Result<List<Note>, DataError>
    suspend fun sync(): EmptyResult<DataError>
}
```

## Domain Layer Contracts

- Pure Kotlin — no Android/framework imports.
- Contains: domain models, data source/repository **interfaces**, error types.
- **Every data source or repository used by a ViewModel must have an interface in `domain`** — enforces that `presentation` never depends on `data`, and enables testing.

### Use cases (optional)

When a rule coordinates more than one repository/data source, or is reused by more than one ViewModel, extract it into a use case: a small domain class with a single `operator fun invoke(...)`. For a plain pass-through call, skip the use case and let the ViewModel call the repository.

```kotlin
class CreateNoteUseCase(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(note: Note): Result<Long, DataError.Local> =
        noteRepository.createNote(note)
}
```

- Concrete class named `<Verb><Noun>UseCase` — no interface and no `Impl` suffix. Tests use the real use case with a fake repository (see **android-unit-testing**); add an interface only if a second implementation really exists.
- Returns the typed `Result<D, E>` from **android-error-handling** (or a `Flow` for observable data) — never `kotlin.Result`/`runCatching` with exception messages.
- Lives in `domain`, is pure Kotlin, and is registered with `factoryOf` (see **android-di-koin**).
 
---
 
## DTOs and Domain Models
 
- Always separate: DTOs (data layer) ↔ Domain Models (domain layer).
- Domain models never go directly into Room entities or Ktor request/response bodies.
- Mappers are simple extension functions living in the data layer alongside the DTO:
 
```kotlin
fun NoteDto.toNote(): Note = Note(id = id, title = title, ...)
fun Note.toNoteDto(): NoteDto = NoteDto(id = id, title = title, ...)
fun NoteEntity.toNote(): Note = ...
fun Note.toNoteEntity(): NoteEntity = ...
```
 
---
 
## Implementations

Name implementations for what makes them unique — never suffix with `Impl`.

### Data source (single source)

```kotlin
class RoomNoteDataSource(private val dao: NoteDao) : NoteLocalDataSource {
    override suspend fun getNotes(): Result<List<Note>, DataError.Local> {
        return try {
            Result.Success(dao.getAllNotes().map { it.toNote() })
        } catch (e: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
```

### Repository (multiple sources)

```kotlin
class OfflineFirstNoteRepository(
    private val localDataSource: NoteLocalDataSource,
    private val remoteDataSource: NoteRemoteDataSource
) : NoteRepository {
    override suspend fun getNotes(): Result<List<Note>, DataError> {
        return remoteDataSource.fetchNotes()
            .onSuccess { notes -> localDataSource.insertAll(notes) }
            .onFailure { localDataSource.getNotes() }
    }
}
```

Use names like `RoomNoteDataSource`, `KtorNoteDataSource`, `OfflineFirstNoteRepository`. The name should tell you what the class wraps or how it behaves.
 
---
 
## Ktor — HttpClient Factory (`core:data`)
 
Configure the client once. Accept the engine externally so tests can swap in a mock engine:
 
```kotlin
object HttpClientFactory {
    fun create(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
        install(ContentNegotiation) { json() }
        install(Auth) {
            bearer {
                loadTokens { /* load from DataStore */ }
                refreshTokens { /* call refresh endpoint, save new tokens */ }
            }
        }
        install(Logging) { logger = Logger.DEFAULT; level = LogLevel.ALL }
        defaultRequest { contentType(ContentType.Application.Json) }
    }
}
```
 
Inject `HttpClient` via Koin. On KMP, add the engine per platform — `ktor-client-okhttp` in `androidMain`, `ktor-client-darwin` in `iosMain` — and provide the `HttpClientEngine` from the `platformModule` actual, so `HttpClientFactory.create(get())` stays in `commonMain`.
 
---
 
## Ktor — Safe Call Helpers (`core:data`)

Use `safeCall` / `responseToResult` helpers and typed extension functions (`HttpClient.get`, `HttpClient.post`, `HttpClient.delete`) to keep data source call sites clean and uniform. See the **android-error-handling** skill for the full implementation of these helpers.

```kotlin
suspend fun getNotes(): Result<List<NoteDto>, DataError.Network> {
    return httpClient.get(route = "/notes")
}
```
 
---
 
## Token Storage
 
Store tokens in DataStore (in `core:data` or a dedicated `:core:auth` / `:feature:auth:data` module). The Ktor `Auth` plugin reads/writes tokens and handles 401 refresh automatically.
 
---
 
## Room on KMP

Room runs on Android and iOS from `commonMain`: database class, entities, DAOs and type converters are all common code (a shared database lives in `core/data/local/` — see **kmp-project-setup**). The only platform-specific piece is where the database file lives.

```kotlin
@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

// Room's KSP processor generates the actuals — no hand-written actual needed
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)   // import kotlinx.coroutines.IO
        .build()
```

The `RoomDatabase.Builder` comes from the `platformModule` (`expect val platformModule: Module`):

```kotlin
// androidMain
actual val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val context = get<Context>()
        Room.databaseBuilder<AppDatabase>(
            context = context,
            name = context.getDatabasePath("app.db").absolutePath
        )
    }
}

// iosMain
actual val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        Room.databaseBuilder<AppDatabase>(name = NSHomeDirectory() + "/app.db")
    }
}
```

and the database + DAOs are provided from `commonMain` (`single { getRoomDatabase(get()) }`, `single { get<AppDatabase>().noteDao() }` — see **android-di-koin**).

- Build setup: plugins `androidx.room` + KSP; `room { schemaDirectory("$projectDir/schemas") }`; dependencies `room-runtime` and `sqlite-bundled` in `commonMain`; the compiler is added **per target** (`kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`) — a bare `ksp(...)` does nothing in KMP.
- Keep entities to primitive columns: store enums as `String` and timestamps as `Long` (map in the mapper). Anything else (`Set<Int>`, `Instant`, …) needs a `@TypeConverter`.
- DAOs may return `Flow<List<Entity>>` for observable queries and `suspend fun` for one-shot work.

---

## Room Migrations
 
Prefer `@Database(autoMigrations = [AutoMigration(from = 1, to = 2)])` (needs `exportSchema = true` and `schemaDirectory`). Use manual `Migration` objects when the schema change is too complex for auto-migration. On KMP a manual `Migration` receives a `SQLiteConnection` — run SQL with `connection.execSQL(...)` (`androidx.sqlite.execSQL`), not `SupportSQLiteDatabase` — and is registered with `builder.addMigrations(...)` before calling `getRoomDatabase(builder)`.
 
---
 
## Offline-First (when applicable)
 
Follow **Room as single source of truth**: fetch from network → persist to Room → expose DB `Flow` to the ViewModel. The ViewModel never observes network responses directly.
 
This pattern is optional — apply it when the project requires offline support.

Observable queries return a `Flow` directly (Room re-emits on every table change); only one-shot calls are wrapped in `Result`:

```kotlin
interface NoteLocalDataSource {
    fun observeNotes(): Flow<List<Note>>                              // Flow — no Result wrapper
    suspend fun insertNote(note: Note): EmptyResult<DataError.Local>  // one-shot — Result
}
```

How a ViewModel turns such a `Flow` into screen state is in **android-presentation-mvi** → *State derived from a Flow*.
 
---
 
## Naming Conventions
 
| Thing | Convention | Example |
|---|---|---|
| Data source interface | `<Entity><Local/Remote>DataSource` | `NoteLocalDataSource`, `NoteRemoteDataSource` |
| Data source impl | describe what makes it unique | `RoomNoteDataSource`, `KtorNoteDataSource` |
| Repository interface | `<Entity>Repository` (multi-source only) | `NoteRepository` |
| Repository impl | describe what makes it unique | `OfflineFirstNoteRepository` |
| DTO | `<Model>Dto` | `NoteDto` |
| Room entity | `<Model>Entity` | `NoteEntity` |
| Mapper | extension fun on source type | `fun NoteDto.toNote()` |
 
---
 
## Checklist: Adding a New Data Source or Repository

- [ ] Define domain model(s) in `feature:domain`
- [ ] Define data source or repository interface in `feature:domain`
- [ ] Define feature-specific error type(s) in `feature:domain` (implement `Error`) — see **android-error-handling** skill
- [ ] Define DTOs and Room entities in `feature:data`
- [ ] Write mappers as extension functions in `feature:data`
- [ ] Implement data source (single source) or repository (multi-source) in `feature:data`, named for what makes it unique
 