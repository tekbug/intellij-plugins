import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.mpesa"
version = "1.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2024.3.5")
        bundledPlugin("com.intellij.java")
        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.Plugin.Java)
    }

    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    pluginConfiguration {
        id = "com.mpesa.mlogs.idea"
        name = "MLogs (@MLF4J)"
        version = project.version.toString()
        description = """
            Provides IntelliJ IDEA support for the MLogs <code>@MLF4J</code> annotation:
            resolves the compile-time <code>private static final com.mpesa.mlogs.MLogger logger</code>
            field with full code completion, type checking, go-to-declaration, and editor diagnostics.
        """.trimIndent()
        changeNotes = """
            <ul>
                <li>Initial release: PsiAugmentProvider and editor Annotator for <code>@MLF4J</code> on classes, enums, and records.</li>
            </ul>
        """.trimIndent()
        vendor {
            name = "M-Pesa"
        }
        ideaVersion {
            sinceBuild = "242"
            untilBuild = provider { null }
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
            .orElse(providers.gradleProperty("intellijPublishToken"))
    }

    pluginVerification {
        ides {
            recommended()
        }
    }
}
