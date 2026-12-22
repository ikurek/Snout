import dev.detekt.gradle.Detekt

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.aboutLibraries) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.buildKonfig) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.detekt) apply true
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.koinCompiler) apply false
    alias(libs.plugins.mokkery) apply false
    alias(libs.plugins.posthogAndroid) apply false
    alias(libs.plugins.sqldelight) apply false
    alias(libs.plugins.composeScreenshot) apply false
}

// `detekt` only checks; `detektFormat` rewrites what the ktlint rules can fix.
detekt {
    autoCorrect = false
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/detekt.yml")
    parallel = true
    source.setFrom(projectDir)
}

tasks.withType<Detekt>().configureEach {
    exclude("**/build/**")
    // Agent worktrees are other branches' checkouts; each is checked on its own branch.
    exclude("**/.claude/**")
}

// Same sources and config as `detekt` (every Detekt task takes its settings from the extension), but fixing what it
// can. It doesn't fail on what is left: run `detekt` afterwards to see that.
tasks.register<Detekt>("detektFormat") {
    description = "Fixes formatting with detekt's autocorrecting rules (ktlint)."
    group = "formatting"
    autoCorrect = true
    ignoreFailures = true
    setSource(detekt.source)
    include("**/*.kt", "**/*.kts")
}

dependencies {
    detektPlugins(libs.detekt.ktlint)
}
