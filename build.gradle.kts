buildscript {
    configurations.classpath {
        // Keep AGP's build-only transitive dependencies above the advisory ranges.
        resolutionStrategy.force(
            "com.google.guava:guava:33.8.0-jre",
            "org.bouncycastle:bcprov-jdk18on:1.87",
            "org.bouncycastle:bcpkix-jdk18on:1.87",
            "org.bouncycastle:bcutil-jdk18on:1.87",
            "org.bitbucket.b_c:jose4j:0.9.7",
            "org.jdom:jdom2:2.0.6.1",
            "org.apache.commons:commons-lang3:3.22.0",
            "org.apache.httpcomponents:httpclient:4.5.14"
        )
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// The only list of languages. To add one, write it here and translate values/strings.xml.
val languages = listOf("en", "iw", "ar", "es", "fr", "de", "it", "pt", "ru", "zh", "ja")

kotlin {
    jvmToolchain(25)
    compilerOptions { allWarningsAsErrors = true }
}

ktlint { version = libs.versions.ktlint.get() }

android {
    namespace = "com.anyremote.remote"
    // Compose 1.13 needs the 37.1+ platform; 37.2 is the newest one installed.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.anyremote.remote"
        minSdk = 26
        targetSdk = 37
        versionCode = 8
        versionName = "0.0.8"
        buildConfigField("String", "LANGUAGES", "\"${languages.joinToString(",")}\"")
    }

    androidResources {
        localeFilters += languages
        generateLocaleConfig = true
    }

    flavorDimensions += "distribution"
    productFlavors {
        // GitHub releases: asks GitHub for a newer version and opens its download link.
        create("github") {
            dimension = "distribution"
            isDefault = true
            buildConfigField("boolean", "IN_APP_UPDATES", "true")
        }
        // F-Droid: no internet access at all. The F-Droid client handles updates.
        create("fdroid") {
            dimension = "distribution"
            buildConfigField("boolean", "IN_APP_UPDATES", "false")
        }
        create("play") {
            dimension = "distribution"
            buildConfigField("boolean", "IN_APP_UPDATES", "false")
        }
    }

    val keystorePassword =
        providers.environmentVariable("ANYREMOTE_KEYSTORE_PASSWORD").orNull
            ?: file("keystore.password").takeIf { it.exists() }?.readText()?.trim()

    signingConfigs {
        // why: this key is worth nothing, it only lets test builds update each other
        create("preview") {
            storeFile = file("test.p12")
            storePassword = "testtest"
            keyAlias = "test"
            keyPassword = "testtest"
        }
        if (keystorePassword != null) {
            create("release") {
                storeFile = file("release.keystore")
                storePassword = keystorePassword
                keyAlias = "key0"
                keyPassword = keystorePassword
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    // AGP otherwise adds an encrypted "Dependency metadata" block, readable only by Google Play,
    // to the APK signing block. F-Droid rejects APKs that carry it, and it isn't needed elsewhere.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxParallelForks = 3
            it.maxHeapSize = "2g"
            it.systemProperty("pictures", rootProject.file("build/pictures").path)
            it.systemProperty("looks", providers.gradleProperty("looks").getOrElse(""))
        }
    }

    lint {
        warningsAsErrors = true
        // Dependabot looks for new versions, and a new one must not break an old build.
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
        // What people try before a release: the same small code, next to the real app.
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            signingConfig = signingConfigs.getByName("preview")
        }
    }

    packaging {
        // This prebuilt AndroidX library is packaged as supplied.
        jniLibs.keepDebugSymbols += "**/libandroidx.graphics.path.so"
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

/** Puts CHANGELOG.md in the app, for the What's new screen. */
abstract class CopyChangelog : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    @get:OutputDirectory
    abstract val assets: DirectoryProperty

    @TaskAction
    fun copy() {
        changelog.get().asFile.copyTo(assets.file("CHANGELOG.md").get().asFile, overwrite = true)
    }
}

val copyChangelog =
    tasks.register<CopyChangelog>("copyChangelog") { changelog = layout.projectDirectory.file("CHANGELOG.md") }

androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(copyChangelog, CopyChangelog::assets)
}

// Lint launches with its own tooling classpath, separate from the Gradle plugins.
configurations.configureEach {
    if (name == "androidLintTool") {
        val patchedModules =
            buildscript.configurations.getByName("classpath").resolutionStrategy.forcedModules.map {
                "${it.group}:${it.name}:${it.version}"
            }
        resolutionStrategy.force(*patchedModules.toTypedArray())
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
