plugins {
    kotlin("jvm") version "2.0.21"
    application
}

application {
    mainClass.set("MainKt")
}

kotlin {
    jvmToolchain(17)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("io.ktor:ktor-client-core:2.3.7")
    implementation("io.ktor:ktor-client-cio:2.3.7")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("com.rometools:rome:2.1.0")
    implementation("com.sun.mail:jakarta.mail:2.0.1")
    implementation("org.slf4j:slf4j-simple:2.0.9")
}
