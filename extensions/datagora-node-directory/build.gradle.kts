plugins {
    `java-library`
}

dependencies {
    api(project(":spi:crawler-spi"))
    implementation(libs.edc.spi.core)
    implementation(libs.edc.lib.json)
    implementation(libs.edc.lib.util)
}
