import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask

plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "app.projectfilefilter"
version = "1.0.0"

repositories {
    mavenCentral {
        // PhpStorm installers are resolved from JetBrains, not Maven Central.
        content { excludeModule("webide", "PhpStorm") }
    }
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        val localIde = providers.gradleProperty("idePath").orNull
        if (localIde != null) local(localIde)
        else phpstorm(providers.gradleProperty("ideVersion").getOrElse("2024.2"))
        pluginVerifier()
    }
}

java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8"; options.release.set(21) }
intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "242"
            untilBuild = provider { null }
        }
    }
    pluginVerification {
        // Fail on binary incompatibility or invalid/missing dependencies. Report
        // internal/deprecated API usage without hiding it: native tree integration
        // currently requires implementation-level platform APIs.
        failureLevel = listOf(
            VerifyPluginTask.FailureLevel.COMPATIBILITY_PROBLEMS,
            VerifyPluginTask.FailureLevel.MISSING_DEPENDENCIES,
            VerifyPluginTask.FailureLevel.INVALID_PLUGIN
        )
        ides { current() }
    }
}

// CI verifies the exact distribution built against the minimum SDK, not a rebuild.
providers.gradleProperty("verificationArchive").orNull?.let { archive ->
    tasks.named<VerifyPluginTask>("verifyPlugin") {
        archiveFile.set(file(archive))
    }
}

