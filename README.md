# LogKMPanion

[![Maven Central](https://img.shields.io/maven-central/v/io.github.idfinance-oss/logkmpanion)](https://img.shields.io/maven-central/v/io.github.idfinance-oss/logkmpanion)

Welcome to **LogKMPanion**!
This Kotlin Multiplatform library is designed to help you observe and manage application logs
across Android and iOS platforms.
With a convenient Ktor plugin, LogKMPanion also allows you to monitor network
request logs effortlessly.

## Key features

- **Log Observation**: Seamlessly observe and manage logs from your application, enabling efficient
  debugging and analysis.
- **Ktor Plugin**: LogKMPanion includes a Ktor plugin that helps you observe network request logs in
  a streamlined and organized manner. Perfect for tracking and debugging network interactions.
- **Environment Switcher**: An optional tab that lets QA and developers point the app at another
  backend host without rebuilding it. The app supplies the environments and applies the switch.

## How to integrate?

1) Add the dependency

```kotlin
implementation("io.github.idfinance-oss:logkmpanion:$version")
```

2) To save log call

```Kotlin
fun addToLogKMPanion(type: LogType, tag: String, message: String)
```

`type` is the level of the line: `VERBOSE`, `DEBUG`, `INFO`, `WARN` or `ERROR`. All logs shows it and
can hide the lines below a chosen level. `DEFAULT` is deprecated and means `DEBUG`.

   With [Napier](https://github.com/AAkira/Napier), install the bundled antilog instead: every line goes to
   `addToLogKMPanion` at its Napier level (`ASSERT` is `ERROR`), the throwable appended to the message.

   ```Kotlin
   Napier.base(LogKMPanionAntilog())
   ```

3) To open log view:

- In Android:

  ```Kotlin
  fun openLogKMPanion(context: Context)
  ```

    - In iOS

        1) add "<key>CADisableMinimumFrameDurationOnPhone</key><true/>" to project info.plist to fix the crash when opening the bottom sheet
        2) get the ViewController instance

      ```Swift
      fun LogKMPanionViewControllerProvider(onClose: () -> Unit): UIViewController
      ```

        2) display it

4) To display api calls:

   Add plugin to Ktor:

    ```Kotlin
    fun logKMPanionNetworkPlugin(sessionId: String = uuid4().toString()) //sessionId argument should be passed in case you have multiple http clients
    ```

## Request ID

Every network entry shows a request ID. Tap it, or type or paste it into the search field, to filter
Network logs and All logs by it. All logs keeps the lines whose text contains the ID, so print it in
your own logs to match them.

The plugin generates a short ID unless the request already carries one under
`LogKMPanionRequestIdKey`. The generated ID is set in the send pipeline, so plugins installed earlier
(Ktor `Logging`, for one) run before it exists. To print the ID in your own logs, set it in `onRequest`
of your own plugin and read it back when you log the call.

The filter matches any part of the text, so use a random ID and not a counter: `1` would also match
`10` and `21`.

```Kotlin
val requestIdPlugin = createClientPlugin("RequestId") {
    onRequest { request, _ ->
        request.attributes.put(LogKMPanionRequestIdKey, uuid4().toString().take(8))
    }
}

HttpClient {
    install(requestIdPlugin)
    install(logKMPanionNetworkPlugin())
}

// in your own plugin, where the request is available
val id = request.attributes.getOrNull(LogKMPanionRequestIdKey)
```

`logkmpanion-no-impl` declares the same key and never sets it, so in release builds a request
carries an ID only if the app puts one.

## Environment switcher

The panel can also switch the app between backend environments. The library knows nothing about
hosts, storage or how a switch is applied: the app supplies an `EnvironmentProvider`, and the
**Environment** tab shows up only while one is registered.

```Kotlin
object AppEnvironmentProvider : EnvironmentProvider {

    override val environments = listOf(
        DebugEnvironment(id = "staging", title = "Staging", host = "staging.example.com"),
        DebugEnvironment(id = "production", title = "Production", host = "example.com"),
        // isHostEditable renders a text field, so an ad-hoc host such as a per-PR
        // review environment can be typed in
        DebugEnvironment(id = "custom", title = "Custom host", host = "", isHostEditable = true),
    )

    override val current: Flow<DebugEnvironment> = ...

    override suspend fun select(id: String, host: String?) {
        // persist the choice and rebuild the network stack;
        // most apps simply restart themselves here
    }
}
```

Register it once during startup, before the panel can be opened:

```Kotlin
LogKMPanion.setEnvironmentProvider(AppEnvironmentProvider)
```

Worth knowing:

- `host` is non-null only for entries with `isHostEditable` and carries the value the user typed.
- Persisting the selection is the app's job, the library stores nothing.
- Implement the provider in Kotlin. `current` is a `Flow`, which Swift cannot construct, so a
  Swift-only implementation is not possible.
- `select` may never return: an app that restarts its process to apply the switch dies inside it.
- Passing `null` removes the provider and hides the tab again.

## Preview

- Android

![Image1](screenshots/Screenshot_Android_1.png)
![Image2](screenshots/Screenshot_Android_2.png)
![Image3](screenshots/Screenshot_Android_3.png)
![Image4](screenshots/Screenshot_Android_4.png)

- iOS

![Image1](screenshots/Screenshot_iOS_1.png)
![Image2](screenshots/Screenshot_iOS_2.png)
![Image3](screenshots/Screenshot_iOS_3.png)

## Technology stack

This project utilizes the following technologies:

- **Kotlin Multiplatform**: A feature of Kotlin that allows writing shared code across multiple platforms, including Android and iOS. 
- **Jetbrains Compose Multiplatform**: A declarative UI framework that enables building UIs for multiple platforms using Kotlin code. 
- **Decompose**: A state management library that provides a way to decompose complex UIs into smaller, manageable components. 
- **Realm**: A lightweight database for mobile applications, used for local data storage across different platforms.

## How to integrate the library only for debug builds?

The library also provides empty implementation (`logkmpanion-no-impl` module) with the same
interface (package name and method class names) as `logkmpanion` module.
So, u can implement `logkmpanion` module in debug builds and use `logkmpanion-no-impl` in release mode.
`EnvironmentProvider` and `DebugEnvironment` are part of that empty implementation too, so a provider
written by the app still compiles in release builds, where `setEnvironmentProvider` does nothing.
Each declaration lives in a file with the same name in both modules, so the generated `LoggerKt`,
`DebugViewViewControllerKt` and other file classes, which Swift and the compiled JVM code refer to,
match as well. `./gradlew check` enforces this: the tests in `api-contract/` call the API listed
there with named arguments against both modules, and `checkApiParity` fails when a
`logkmpanion-no-impl` file has no counterpart at the same path in `logkmpanion`. A public API added
to `logkmpanion` goes to `logkmpanion-no-impl` and to `api-contract/` in the same change; nothing
checks that direction automatically.

```kotlin
implementation("io.github.idfinance-oss:logkmpanion-no-impl:$version")
```
