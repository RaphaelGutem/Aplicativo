import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
    id("com.google.gms.google-services")
}

jacoco {
    toolVersion = "0.8.14"
}

android {
    namespace = "com.example.ajudacidado"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        val proxyUrl = providers.gradleProperty("vozCidada.aiProxyUrl").orElse("").get().trim()
        require(proxyUrl.isEmpty() || URI(proxyUrl).let {
            it.scheme == "https" && !it.host.isNullOrBlank() && it.rawUserInfo == null && it.rawQuery == null && it.rawFragment == null
        }) { "Use um endpoint HTTPS sem credenciais na URL" }
        buildConfigField("String", "AI_PROXY_URL", "\"$proxyUrl\"")
        for ((field, property) in mapOf("FIREBASE_PROJECT_ID" to "firebase.projectId", "FIREBASE_APP_ID" to "firebase.appId", "FIREBASE_API_KEY" to "firebase.apiKey")) {
            val value = providers.gradleProperty(property).orElse("").get()
            require(value.none { it == '"' || it == '\\' || it.isISOControl() }) { "Configuração Firebase inválida" }
            buildConfigField("String", field, "\"$value\"")
        }
        applicationId = "com.example.ajudacidado"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            buildConfigField("boolean", "FIREBASE_EMULATORS", "false")
            optimization {
                enable = false
            }
        }
        debug {
            buildConfigField("boolean", "FIREBASE_EMULATORS", providers.gradleProperty("firebase.emulators").orElse("false").get().also {
                require(it == "true" || it == "false")
            })
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    // 35.x exige metadados Kotlin 2.4; preservar o compilador 2.2 do projeto.
    implementation(platform("com.google.firebase:firebase-bom:34.4.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.work.runtime)
    androidTestImplementation(libs.androidx.work.testing)
    ksp(libs.androidx.room.compiler)
    implementation("com.google.firebase:firebase-analytics")
}

tasks.register<JacocoReport>("jacocoTestDebugUnitTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val excludes = listOf("**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/*Test*.*")
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) { exclude(excludes) },
        fileTree(layout.buildDirectory.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes")) { exclude(excludes) }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec") })
}

tasks.register<JacocoReport>("jacocoCoreCoverageReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            include(
                "**/domain/model/**",
                "**/domain/usecase/**",
                "**/data/repository/**",
                "**/ui/*ViewModel*.class",
                "**/data/local/dao/DemandaDao*.class"
            )
            exclude("**/*_Impl*.class") // Implementações geradas pelo Room; helpers autorais permanecem.
        }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec") })
}

tasks.register<JacocoCoverageVerification>("checkCoreCoverage") {
    dependsOn("jacocoCoreCoverageReport")
    classDirectories.setFrom(tasks.named<JacocoReport>("jacocoCoreCoverageReport").get().classDirectories)
    executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec") })
    doFirst {
        require(classDirectories.files.isNotEmpty()) { "Não há classes centrais para medir" }
        require(executionData.files.any { it.exists() && it.length() > 0 }) { "Não há execução JaCoCo válida" }
    }
    violationRules { rule { limit { counter = "LINE"; value = "COVEREDRATIO"; minimum = "0.70".toBigDecimal() } } }
}
