import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeCompile
import org.jetbrains.kotlin.konan.target.HostManager

plugins {
    kotlin("multiplatform") version "2.3.10"
    id("de.undercouch.download") version "5.6.0"
}

group = "com.example"
version = "0.1"

//=========================================================================================================
//                                                Building
//=========================================================================================================

val isLinux = System.getProperty("os.name") == "Linux"
val isMac = System.getProperty("os.name") == "Mac OS X"

val sqliteDownloadLink = "https://www.sqlite.org/2025/sqlite-amalgamation-3500400.zip"
val sqliteVersion = sqliteDownloadLink.removeSuffix(".zip").substringAfterLast("-")
val sqliteAllSourcesFolder = layout.buildDirectory.get().asFile.resolve("sqlite_src")
val sqliteDownloadFile = sqliteAllSourcesFolder.resolve("sqlite-amalgamation-$sqliteVersion.zip")
val sqliteExactVersionSourcesFolder = sqliteAllSourcesFolder.resolve("sqlite-amalgamation-$sqliteVersion")

val downloadSQLiteSources by tasks.registering(Download::class) {
    src(sqliteDownloadLink)
    dest(sqliteDownloadFile)
    overwrite(false)
}

val unzipSQLiteSources by tasks.registering(Copy::class) {
    dependsOn(downloadSQLiteSources)
    from(zipTree(downloadSQLiteSources.get().dest))
    into(sqliteAllSourcesFolder)
}

kotlin {
    @Suppress("OPT_IN_USAGE")
    applyDefaultHierarchyTemplate {}
    js {
        binaries.library()
        browser()
        compilerOptions {
            freeCompilerArgs.add("-Xes-long-as-bigint")
        }
        useEsModules() // should it be here? I'm not sure...
    }
    mingwX64()
    linuxX64()
    linuxArm64()
    macosX64()
    macosArm64()

    targets.withType<KotlinNativeTarget> {
        val main by this.compilations.getting
        val sqlite3 by main.cinterops.creating {
            includeDirs(sqliteExactVersionSourcesFolder.absolutePath)
        }
    }

    sourceSets {
        all {
            languageSettings.apply {
                optIn("kotlin.experimental.ExperimentalNativeApi")
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlinx.cinterop.BetaInteropApi")
            }
        }
        val commonMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
                implementation("io.kotest:kotest-assertions-core:6.0.7")
            }
        }
        val nativeMain by getting
        val nativeTest by getting
        val jsMain by getting {
            dependencies {
                implementation(npm("@sqlite.org/sqlite-wasm", "3.51.2-build6"))
                implementation(devNpm("copy-webpack-plugin", "13.0.1"))
            }
        }
    }
}

tasks.withType<KotlinNativeCompile> {
    compilerOptions {
        freeCompilerArgs.addAll(
            when {
                HostManager.hostIsLinux -> listOf(
                    "-linker-options",
                    "-lsqlite3 -L/usr/lib/x86_64-linux-gnu -L/usr/lib"
                )
                HostManager.hostIsMingw -> listOf(
                    "-linker-options",
                    "-lsqlite3 -Lc:\\msys64\\mingw64\\lib"
                )
                else                    -> listOf(
                    "-linker-options",
                    "-lsqlite3"
                )
            }
        )
    }
}

tasks.withType<KotlinNativeCompile> {
    dependsOn(unzipSQLiteSources)
}

tasks.filter { it.name.startsWith("cinterop") }.forEach {
    it.dependsOn(unzipSQLiteSources)
}

if (isMac) {
    project.afterEvaluate {
        val disconnectFromCheck = listOf(
            "linuxX64Test",
            "linuxArm64Test",
            "mingwX64Test",
            "allTests",
        )
        tasks.getByName("check") {
            setDependsOn(
                dependsOn.filter {
                    when (it) {
                        is Provider<*> -> {
                            when (val provided = it.get()) {
                                is Task -> provided.name !in disconnectFromCheck
                                else    -> true
                            }
                        }
                        is String      -> it !in disconnectFromCheck
                        else           -> true
                    }
                }
            )
        }
    }
}
