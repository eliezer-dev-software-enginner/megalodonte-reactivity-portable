<p align="center">
  <img src="docs/images/megalodonte-logo.png" width="180" alt="Megalodonte logo">
</p>

# Megalodonte Reactivity Portable

This Java library packages the platform-neutral state utilities from `megalodonte-reactivity-desktop`: `ComputedState`, `ListenerManager`, `ForEachState` and `v2.ListState`. It supports derived values, observable lists and list-to-component reconciliation without the desktop rendering code. Gradle copies the four source files at build time; this repository does not maintain a second implementation.

It depends only on `megalodonte-core` and emits Java 17 bytecode. It excludes the JavaFX `Show` component, examples and the desktop module descriptor. Android supplies its own conditional rendering component.

## Installation and build prerequisites

Applications normally consume the independently tagged JitPack artifact:

```kotlin
repositories { mavenCentral(); maven { url = uri("https://jitpack.io") } }
dependencies {
    implementation("com.github.eliezer-dev-software-enginner:megalodonte-reactivity-portable:0.0.0")
}
```

The included Gradle wrapper uses Gradle 9.2.0. The build requires a JDK 25 toolchain and produces Java 17 bytecode. Check out `megalodonte-reactivity-desktop` beside this repository: the `preparePortableSources` task reads its Java files from `../megalodonte-reactivity-desktop/src/main/java`. A standalone checkout without those files cannot build the intended artifact.
On JitPack, `jitpack.yml` creates that sibling checkout from an explicitly
pinned reactivity tag; update it only after that tag builds successfully.

The build resolves `megalodonte:megalodonte-core:1.0.0-beta` from Maven Local or Maven Central. If it is unavailable in your configured repositories, check out `megalodonte-core` and publish it to Maven Local first:

```sh
cd ../megalodonte-core
./gradlew check publishToMavenLocal
cd ../megalodonte-reactivity-portable
./gradlew check publishToMavenLocal
```

Run these commands from the root of this repository. `check` runs the portable state checks; `publishToMavenLocal` publishes the library for local consumers.

## Use

For local ecosystem development, publish the library to Maven Local, add
`mavenLocal()` to the consumer, and declare:

```kotlin
implementation("megalodonte:megalodonte-reactivity-portable:1.0.0-beta")
```

For example, a `ComputedState` follows its declared dependencies:

```java
import megalodonte.ComputedState;
import megalodonte.base.state.State;

State<String> name = State.of("Ada");
ComputedState<Integer> length = ComputedState.of(() -> name.get().length(), name);
name.set("Grace");
System.out.println(length.get()); // 5
length.close();
```

Do not combine this artifact with desktop `megalodonte-reactivity-desktop` on one classpath: both contain classes with the same names. Close `ComputedState` and `ForEachState` when their owning view is disposed so dependency observations are released.

## License

This project is licensed under the [MIT License](LICENSE).
