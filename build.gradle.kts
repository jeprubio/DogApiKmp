plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kmmBridge) apply false
    alias(libs.plugins.dependencies)
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
}

// ---------------------------------------------------------------------------------------------
// ktlint (+ Compose rules) for every Kotlin source and Gradle script in the repo.
//   ./gradlew ktlintCheck   -> verify (used by CI)
//   ./gradlew ktlintFormat  -> auto-format
// Rule configuration lives in the root .editorconfig.
//
// ktlint runs in its own JVM process (JavaExec) so its embedded Kotlin compiler never clashes
// with the Kotlin Gradle plugin on the build classpath.
// ---------------------------------------------------------------------------------------------
val ktlint: Configuration =
    configurations.create("ktlint") {
        isCanBeConsumed = false
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
            attribute(
                TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
                objects.named(TargetJvmEnvironment.STANDARD_JVM),
            )
        }
    }

dependencies {
    ktlint(libs.ktlint.cli)
    ktlint(libs.compose.rules.ktlint)
}

val ktlintMainClass = "io.github.ktlint.core.Main"
val ktlintPatterns =
    listOf(
        "**/src/**/*.kt",
        "**/*.gradle.kts",
        "!**/build/**",
    )

tasks.register<JavaExec>("ktlintCheck") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Check Kotlin code style with ktlint."
    classpath = ktlint
    mainClass.set(ktlintMainClass)
    args = listOf("--relative") + ktlintPatterns
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Fix Kotlin code style deviations with ktlint."
    classpath = ktlint
    mainClass.set(ktlintMainClass)
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args = listOf("-F", "--relative") + ktlintPatterns
}
