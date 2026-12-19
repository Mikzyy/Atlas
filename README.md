[![Atlas banner](https://raw.githubusercontent.com/Mikzyy/Atlas/master/.github/assets/atlas_banner.png)](https://github.com/Mikzyy/Atlas)

Atlas is a lightweight, modular Java utility library for Minecraft server plugins (`Paper` & `Common`).

<img alt="Available for Paper" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/paper_vector.svg">

---

## Installation

Replace `VERSION` with the latest release from [`repo.mikzyy.dev`](https://repo.mikzyy.dev/releases) (e.g., `1.1.0`).

### Gradle (Kotlin DSL)
```kotlin
repositories {
    mavenCentral()
    maven("https://repo.mikzyy.dev/releases")
}

dependencies {
    implementation("dev.mikzyy:atlas-paper:VERSION")
}
```

### Gradle (Groovy)
```groovy
repositories {
    mavenCentral()
    maven { url 'https://repo.mikzyy.dev/releases' }
}

dependencies {
    implementation 'dev.mikzyy:atlas-paper:VERSION'
}
```

### Maven
```xml
<repositories>
    <repository>
        <id>mikzyy-repo</id>
        <url>https://repo.mikzyy.dev/releases</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>dev.mikzyy</groupId>
        <artifactId>atlas-paper</artifactId>
        <version>VERSION</version>
    </dependency>
</dependencies>
```

> **Tip:** Shade and relocate `dev.mikzyy.atlas` into your plugin JAR (using the Gradle Shadow plugin) so multiple plugins running different versions of Atlas never conflict at runtime:
> ```kotlin
> shadowJar {
>     relocate("dev.mikzyy.atlas", "your.package.libs.atlas")
> }
> ```

---

---

## Quick Start

Initialize `AtlasPaper` in your plugin's `onEnable()` and shut it down cleanly in `onDisable()`:

```java
@Override
public void onEnable() {
    // Simple initialization (no prefix needed)
    AtlasPaper.init(this);

    // Or configure options like a global message prefix
    AtlasPaper.init(this, AtlasOptions.builder()
            .prefix("<green><b>MyPlugin</b></green> <dark_gray>»</dark_gray> ")
            .build());
}

@Override
public void onDisable() {
    AtlasPaper.shutdown();
}
```

---

## License

This project is licensed under the [MIT License](LICENSE).