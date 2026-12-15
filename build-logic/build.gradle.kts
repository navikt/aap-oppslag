plugins {
    `kotlin-dsl`
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    implementation("org.jetbrains.kotlin:kotlin-serialization:2.5.0")

    testImplementation(gradleTestKit())
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}
