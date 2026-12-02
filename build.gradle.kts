plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "app.projectfilefilter"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        val localIde = providers.gradleProperty("idePath").orNull
        if (localIde != null) local(localIde)
        else phpstorm(providers.gradleProperty("ideVersion").getOrElse("2026.1.4"))
    }
}

java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8"; options.release.set(21) }
intellijPlatform { pluginConfiguration { ideaVersion { sinceBuild = "261"; untilBuild = "261.*" } } }
