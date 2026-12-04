plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktor)
}

group = "opensuite.mcp"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.re2j:re2j:1.8")
    compileOnly(files(
        providers.gradleProperty("opensuiteHostJar")
            .orElse(providers.environmentVariable("OPENSUITE_HOST_JAR"))
            .orElse("local/opensuite-host.jar")
            .get()
    ))
    implementation(libs.bundles.ktor.server)
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.mcp.kotlin.sdk)
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("opensuite.mcp.NativeServerKt")
}

tasks.shadowJar {
    archiveFileName.set("opensuite-mcp-server-${project.version}.jar")
    mergeServiceFiles()
    exclude("META-INF/*.SF")
    exclude("META-INF/*.RSA")
    exclude("META-INF/*.DSA")
    exclude("module-info.class")
}
