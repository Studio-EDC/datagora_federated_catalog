plugins {
    `java-library`
    id("application")
    alias(libs.plugins.shadow)
}

val edcVersion = libs.versions.edc.get()

dependencies {
    runtimeOnly(project(":dist:bom:federatedcatalog-base-bom"))
    implementation(project(":extensions:datagora-node-directory"))

    implementation(libs.edc.spi.core)
    implementation(libs.edc.lib.json)
    implementation(libs.edc.lib.util)
    implementation("org.eclipse.edc:token-lib:$edcVersion")
    implementation("org.eclipse.edc:jwt-signer-spi:$edcVersion")
}

application {
    mainClass.set("org.eclipse.edc.boot.system.runtime.BaseRuntime")
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    mergeServiceFiles()
    archiveFileName.set("fc.jar")
}

edcBuild {
    publish.set(false)
}
