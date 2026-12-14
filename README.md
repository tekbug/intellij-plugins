# MLogs (`@MLF4J`) IntelliJ IDEA plugin

Standalone JetBrains IntelliJ Platform plugin built with the official `org.jetbrains.intellij.platform` Gradle plugin. It resolves the `private static final MLogger logger` field that `@MLF4J` injects at compile time.

## What it does

- Resolves `logger` on every `@MLF4J` class, enum, and record with autocomplete, type checking, and hover documentation.
- Maps Go to Declaration (`Cmd+Click` or `Ctrl+Click`) on `logger` to the `@MLF4J` annotation.
- Reports `MLF4JProcessor` diagnostics in the editor: an error on interfaces and annotations, and a warning when the type already declares a `logger` field.

## Build, test, and package

```bash
cd mlogs-intellij-plugin

# Run headless IntelliJ PSI and highlighting tests
./gradlew test

# Build build/distributions/mlogs-intellij-plugin-1.1.0.zip
./gradlew buildPlugin

# Launch a sandboxed IntelliJ IDEA instance with this plugin loaded
./gradlew runIde

# Run JetBrains Plugin Verifier against recommended IDE versions
./gradlew verifyPlugin
```

To install the local build in IntelliJ IDEA, open **Settings**, then **Plugins**, click the gear icon, choose **Install Plugin from Disk...**, and select `build/distributions/mlogs-intellij-plugin-1.1.0.zip`.

## Publish to JetBrains Marketplace

```bash
cd mlogs-intellij-plugin
export PUBLISH_TOKEN="<jetbrains-marketplace-permanent-token>"
# Optional signing variables: CERTIFICATE_CHAIN, PRIVATE_KEY, PRIVATE_KEY_PASSWORD
./gradlew publishPlugin
```
