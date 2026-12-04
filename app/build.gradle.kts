import com.github.triplet.gradle.androidpublisher.ReleaseStatus
import com.github.triplet.gradle.androidpublisher.ResolutionStrategy
import java.io.File
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.play.publisher)
}

val localDir = rootProject.file(".local")
val keystorePropsFile = localDir.resolve("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.isFile) {
        FileInputStream(keystorePropsFile).use { load(it) }
    }
}

fun signingValue(propKey: String, envKey: String): String? =
    keystoreProps.getProperty(propKey)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envKey)?.takeIf { it.isNotBlank() }

val releaseStoreFilePath = signingValue("storeFile", "KEYSTORE_PATH")
val releaseStoreFile = releaseStoreFilePath?.let { path ->
    val raw = File(path)
    if (raw.isAbsolute) raw else localDir.resolve(path)
}?.takeIf { it.isFile }
val releaseStorePassword = signingValue("storePassword", "KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "KEY_PASSWORD")

val hasReleaseSigning = releaseStoreFile != null &&
    releaseStorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null

val appVersionCode = providers.gradleProperty("appVersionCode")
    .map { it.toInt() }
    .orElse(1)
    .get()

val appVersionName = providers.gradleProperty("appVersionName")
    .orElse("1.0.0")
    .get()

android {
    namespace = "com.dorely.babyproofpainting"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dorely.babyproofpainting"
        minSdk = 24
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

val playServiceAccountFile = System.getenv("ANDROID_PUBLISHER_CREDENTIALS")
    ?.takeIf { it.isNotBlank() }
    ?.let { file(it) }
    ?: localDir.resolve("play-service-account.json")

val hasPlayCredentials = playServiceAccountFile.isFile
val playAutoVersion = providers.gradleProperty("playAutoVersion")
    .map { it.toBoolean() }
    .orElse(false)
    .get()

play {
    enabled.set(hasPlayCredentials)
    if (hasPlayCredentials) {
        serviceAccountCredentials.set(playServiceAccountFile)
    }
    defaultToAppBundles.set(true)
    track.set(providers.gradleProperty("playTrack").orElse("internal"))
    releaseStatus.set(ReleaseStatus.COMPLETED)
    resolutionStrategy.set(
        if (hasPlayCredentials && playAutoVersion) {
            ResolutionStrategy.AUTO
        } else {
            ResolutionStrategy.FAIL
        },
    )
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.ktx)

    testImplementation(libs.junit)
}
