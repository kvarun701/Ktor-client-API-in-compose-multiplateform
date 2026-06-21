This is a Kotlin Multiplatform project targeting Android, iOS, Web.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Web tests:
  - Wasm target: `./gradlew :shared:wasmJsTest`
  - JS target: `./gradlew :shared:jsTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

## 📘 Student Study Guide: Compose Multiplatform Login Anatomy

This section provides a structured guide to key Android/Kotlin Multiplatform concepts: Jetpack Compose State Management and Kotlin Coroutines.

---

### 1. Jetpack Compose State Management

State in Jetpack Compose is used to control what is displayed on the screen. When state changes, Compose automatically updates the UI (a process called **recomposition**).

#### 🔍 Anatomy of a State Declaration

Consider the following line of code:
```kotlin
var showContent by remember { mutableStateOf(false) }
```

Here is a token-by-token breakdown of this statement:

| Keyword / Token | Part of Speech | Role & Meaning in Jetpack Compose |
| :--- | :--- | :--- |
| `var` | Keyword | Declares a **mutable variable** (one whose value can be reassigned). |
| `showContent` | Identifier | The **name of the variable** representing the state. |
| `by` | Keyword | Kotlin's **property delegate** syntax. It routes getter/setter calls directly to the underlying `MutableState` object. |
| `remember` | Function | A Compose function that **caches** the state object in memory so it is not recreated on every recomposition. |
| `mutableStateOf` | Function | Creates an observable `MutableState<T>` container. When its `.value` changes, Compose is notified to recompose the UI. |
| `false` | Literal | The **initial value** stored inside the mutable state object. |

---

#### 💡 Property Delegation (`by` vs `=`)

There are two primary patterns to declare mutable state in Compose. Both are valid, but they change how you access and update the state variable.

##### Pattern 1: Explicit Reference (No `by` delegate)
```kotlin
val showContent = remember { mutableStateOf(false) }

// Usage:
showContent.value = true // Must access the .value property explicitly
```
> [!NOTE]
> We use `val` here because the reference to the `MutableState` container itself never changes; only the wrapped value inside it is updated.

##### Pattern 2: Property Delegate (Using `by`)
```kotlin
var showContent by remember { mutableStateOf(false) }

// Usage:
showContent = true // Directly assign/read without .value
```
> [!TIP]
> The `by` keyword delegates the getter and setter. Under the hood, Kotlin maps `showContent = true` to `showContent.value = true`. We must use `var` because the variable itself acts as if it is mutable.

> [!WARNING]
> Avoid writing `var showContent = remember { mutableStateOf(false) }` (using `var` with `=` instead of `by`). This is an anti-pattern because the `MutableState` container reference itself is never reassigned.

---

#### 🔄 `remember` vs `rememberSaveable`

While both functions preserve state, they handle different lifecycles:

| Feature / Aspect | `mutableStateOf` | `rememberSaveable` |
| :--- | :--- | :--- |
| **What it is** | Creates an observable state wrapper | Caches state across recompositions **and** configuration changes |
| **Purpose** | Triggers recomposition when changed | Restores state after screen rotations or process death |
| **State Persistence**| Does not persist by itself (resets if Composable is recreated) | Persists state via Android's `Bundle` mechanism |

##### Behavior Comparison

| Scenario | `remember { mutableStateOf(...) }` | `rememberSaveable { mutableStateOf(...) }` |
| :--- | :---: | :---: |
| **Recomposition** | ✅ State Retained | ✅ State Retained |
| **Screen Rotation / Config Change** | ❌ State Lost | ✅ State Retained |
| **Process Death** | ❌ State Lost | ✅ State Retained |

> [!IMPORTANT]
> - Use `remember` for transient state that doesn't need to survive configuration changes (e.g., temporary animation toggles).
> - Use `rememberSaveable` for user-interacted input that must survive rotation (e.g., text fields, form selections). Note that `rememberSaveable` only supports types that can be saved in a `Bundle` (primitives, strings, Parcelable). For custom classes, you must define a custom `Saver`.
> - For complex business logic or shared state, prefer managing it inside a `ViewModel`.

---

### 2. Kotlin Coroutines & Concurrency

Kotlin uses **coroutines** to perform tasks concurrently in a clear, sequential style without blocking the main execution threads.

#### 🛠️ Coroutine Builders & Scope Functions

| Builder / Function | Returns | Blocks Thread? | Primary Use Case & Best Practice |
| :--- | :---: | :---: | :--- |
| **`launch`** | `Job` | ❌ No | **Fire-and-forget** tasks where you don't need a return value (e.g., logging, analytics). |
| **`async`** | `Deferred<T>` | ❌ No | **Parallel computation** where you need a result returned. Use `.await()` to retrieve it. |
| **`runBlocking`** | `T` | ⚠️ Yes | Bridges non-suspending code (like `main()` or unit tests) to suspending functions. **Never use on Android Main thread.** |
| **`withContext`** | `T` | ❌ No | **Switches thread dispatchers** dynamically (e.g., shifting CPU-heavy work to `Dispatchers.Default` or IO work to `Dispatchers.IO`). |
| **`coroutineScope`** | `T` | ❌ No | Creates a structured scope. Suspends the caller and waits for all child coroutines to complete. |

---

#### ⚖️ Key Comparisons

##### 1. `launch` vs `async`
* **`launch`** starts a coroutine and returns immediately. You cannot retrieve a result value from it.
  ```kotlin
  coroutineScope.launch {
      sendAnalyticsEvent() // Fire-and-forget
  }
  ```
* **`async`** starts a coroutine and returns a `Deferred<T>`. You call `.await()` on the deferred object to get the result.
  ```kotlin
  val userDeferred = async { fetchUser() }
  val user = userDeferred.await() // Suspends until fetchUser() returns
  ```

##### 2. `runBlocking` vs `coroutineScope`
* **`runBlocking`** is a regular function that blocks the thread it runs on. It is an anti-pattern in Android UI code.
* **`coroutineScope`** is a suspending function. It suspends the current coroutine, allowing the underlying thread to perform other tasks while waiting.

##### 3. Structured Concurrency with `coroutineScope`
Use `coroutineScope` when you need to run multiple asynchronous operations in parallel and wait for all of them to finish before returning.

```kotlin
suspend fun fetchUserData(): UserResult = coroutineScope {
    // These two network calls run in parallel
    val userDeferred = async { fetchUser() }
    val postsDeferred = async { fetchPosts() }

    // Wait for both to complete and return the combined result
    UserResult(
        user = userDeferred.await(),
        posts = postsDeferred.await()
    )
}
```

---

### 3. Ktor Client Networking in Kotlin Multiplatform

**Ktor** is an asynchronous client-server framework built by JetBrains from the ground up in Kotlin. In Kotlin Multiplatform (KMP), the Ktor Client is the industry standard for executing network calls.

#### ❓ Why Ktor in Kotlin Multiplatform?

In KMP, you want to write your business logic and networking code **once** in the shared `commonMain` source set. Without Ktor, you would have to define `expect`/`actual` declarations and write platform-specific networking boilerplate using Java's `HttpURLConnection`, Apple's `NSURLSession`, and JavaScript's `fetch()`.

Ktor solves this by offering a **unified multiplatform API**. You write one request block in `commonMain`, and Ktor automatically routes it through the appropriate native HTTP engine on each device at runtime.

---

#### ⚙️ How Ktor Works: Core & Engines

Ktor is structured into a **Core Shell** and **Platform Engines**:

```
                  ┌──────────────────────────────┐
                  │      Ktor Client Core        │  ◄── Shared code (commonMain)
                  │      (HTTP Request DSL)      │
                  └──────────────┬───────────────┘
                                 │
          ┌───────────────────────┼───────────────────────┐
          ▼                       ▼                       ▼
 ┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
 │  OkHttp Engine  │     │  Darwin Engine  │     │    JS Engine    │  ◄── Platform Engines
 │    (Android)    │     │      (iOS)      │     │  (Web/WasmJs)   │
 └─────────────────┘     └─────────────────┘     └─────────────────┘
```

1. **`ktor-client-core`**: Provides the syntax, request builders (`get`, `post`), configuration blocks, and plugins.
2. **Platform Engines**: Actual networking tasks are delegated to libraries native to each target platform:
   * **Android**: `ktor-client-okhttp` (uses Square's efficient OkHttp client).
   - **iOS**: `ktor-client-darwin` (uses Apple's native `NSURLSession`).
   - **Web (JS/WasmJs)**: Built-in engine that maps calls directly to the browser's asynchronous `fetch` API.

---

#### 🛠️ Ktor Project Setup

To use Ktor in a multiplatform project, it must be added to both `libs.versions.toml` and the shared module's build script:

##### 1. Version Catalog (`libs.versions.toml`)
```toml
[versions]
ktor = "3.0.0"

[libraries]
ktor-client-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-client-okhttp = { module = "io.ktor:ktor-client-okhttp", version.ref = "ktor" }
ktor-client-darwin = { module = "io.ktor:ktor-client-darwin", version.ref = "ktor" }
```

##### 2. Shared Module Build Script (`shared/build.gradle.kts`)
```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.ktor.client.core) // Core DSL
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp) // OkHttp for Android
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin) // Darwin for iOS
        }
    }
}
```

---

#### 💻 Ktor Usage in this Project

We implemented our entire authentication request in Ktor in the shared file **[PlatformNetwork.kt](file:///Users/varun/AndroidStudioProjects/logintut/shared/src/commonMain/kotlin/com/ganesh/logintut/PlatformNetwork.kt)**:

```kotlin
// 1. Instantiate the multiplatform HttpClient
// (Ktor automatically resolves the correct platform engine from the classpath)
private val httpClient = HttpClient()

fun apiLogin(
    email: String,
    password: String,
    onResult: (success: Boolean, responseText: String) -> Unit
) {
    // 2. Resolve host dynamically based on platform diagnostics
    val platformName = getPlatform().name
    val host = when (platformName) {
        "Android Emulator" -> "10.0.2.2"
        "Android Device", "iOS Device" -> "192.168.1.41"
        else -> "127.0.0.1" // iOS Simulator / Web browser
    }

    // 3. Fire request asynchronously inside a Coroutine Scope
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val response: HttpResponse = httpClient.post("http://$host:8080/api/auth/login") {
                contentType(ContentType.Application.Json)
                setBody("""{"email":"$email","password":"$password"}""")
            }
            
            // 4. Extract status and body text
            val isSuccess = response.status == HttpStatusCode.OK
            val bodyText = response.bodyAsText()
            onResult(isSuccess, bodyText)
        } catch (e: Exception) {
            onResult(false, e.message ?: "Connection error occurred")
        }
    }
}
```

> [!TIP]
> - `HttpClient()` initialized without parameters automatically instantiates the default platform engine available.
> - `response.bodyAsText()` reads the response body stream into a Kotlin `String` asynchronously.
> - Ktor requests are suspendable computations, so they must be executed inside a coroutine launcher (like `launch` or `async`).

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/#compose-multiplatform),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).