plugins { kotlin("multiplatform") }

kotlin {
    jvm()
    val macosTargets = listOf(macosArm64())
    macosTargets.forEach { target ->
        target.binaries.framework {
            baseName = "AksharEngine"
            isStatic = false
        }
    }
    sourceSets {
        commonTest.dependencies { implementation(kotlin("test")) }
        jvmMain.dependencies { implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0") }
        jvmTest.dependencies { implementation(kotlin("test-junit5")) }
    }
}

tasks.withType<Test> { useJUnitPlatform() }
