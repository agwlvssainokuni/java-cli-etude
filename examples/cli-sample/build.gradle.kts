/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import net.ltgt.gradle.errorprone.errorprone
import org.springframework.boot.gradle.plugin.SpringBootPlugin
import java.util.concurrent.Callable

// CLI の仕組み（cherry.cli:java-cli-etude）を使うアプリケーションの事例。実行可能 JAR を作る。
plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.errorprone)
    alias(libs.plugins.spotless)
    jacoco
}

group = "cherry.cli.example"
version = "0.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

// 依存とプラグインの版は、ルートのバージョンカタログ（../../gradle/libs.versions.toml）に書く。
// ライブラリの版は Spring Boot の BOM（Gradle の platform）でそろえる。
// 仕組みは座標 cherry.cli:java-cli-etude で書き、settings.gradle.kts の includeBuild で置き換える
// （Spring Boot と基盤は、仕組みが api で渡す）。
// 仕組みと基盤の ArchUnit のルールは、それぞれの testFixtures から取り込む。
dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation(libs.cli.etude)

    errorprone(libs.errorprone.core)
    errorprone(libs.nullaway)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(testFixtures(libs.cli.etude))
    testImplementation(testFixtures(libs.file.space.manager))
    testRuntimeOnly(libs.junit.platform.launcher)
}

// NullAway の設定（Error Prone の引数の列）。基盤と同じ値を使う。
val nullAwayArgs = listOf(
    "-Xep:NullAway:ERROR",
    "-XepOpt:NullAway:OnlyNullMarked=true",
    "-XepOpt:NullAway:JSpecifyMode=true",
)

tasks.test {
    useJUnitPlatform()

    // カバレッジの計測の仕掛けは、事例のクラス（cherry.cli.example）だけに入れる。
    extensions.configure<JacocoTaskExtension> {
        includes = listOf("cherry.cli.example.*")
    }
    // テストのあと（失敗したときも含む）に、カバレッジの報告を作る。
    finalizedBy(tasks.jacocoTestReport)
}

// カバレッジの計測。Gradle の既定の版は Java 25 のクラスファイルに対応しない恐れがあるので、版を固定する。
jacoco {
    toolVersion = libs.versions.jacoco.get()
}

// カバレッジの報告。対象は事例の本体（main）のクラスだけ（既定）、形式は HTML と XML。
// 下限の検査（jacocoTestCoverageVerification）は設定しない。
tasks.jacocoTestReport {
    reports {
        html.required = true
        xml.required = true
        csv.required = false
    }
}

// -Xlint:all -Werror により、Error Prone の警告もビルドの失敗になる。
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror", "-parameters"))
}

// ライセンスヘッダ（LICENSE の付録の定型文）。ルートの build.gradle.kts と同じ文面を使う。
val licenseHeader = listOf(
    "/*",
    " * Copyright \$YEAR agwlvssainokuni",
    " *",
    " * Licensed under the Apache License, Version 2.0 (the \"License\");",
    " * you may not use this file except in compliance with the License.",
    " * You may obtain a copy of the License at",
    " *",
    " *     http://www.apache.org/licenses/LICENSE-2.0",
    " *",
    " * Unless required by applicable law or agreed to in writing, software",
    " * distributed under the License is distributed on an \"AS IS\" BASIS,",
    " * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.",
    " * See the License for the specific language governing permissions and",
    " * limitations under the License.",
    " */",
    "",
).joinToString("\n", postfix = "\n")

val javaHeaderDelimiter = """(package |import |/\*\*|@)"""

// ライセンスヘッダの付与（spotlessApply）と確認（spotlessCheck。check に含まれる）。
spotless {
    java {
        licenseHeader(licenseHeader, javaHeaderDelimiter)
    }
    format("javaPackageInfo") {
        target(files(Callable { sourceSets.map { it.allJava.matching { include("**/package-info.java") } } }))
        licenseHeader(licenseHeader, javaHeaderDelimiter)
    }
    kotlinGradle {
        licenseHeader(licenseHeader, """(?!/\*)\S""")
    }
}

// NullAway は本体（main）だけで有効にする。
tasks.named<JavaCompile>("compileJava") {
    options.errorprone.errorproneArgs.addAll(nullAwayArgs)
}

// test では、NullAway だけを無効にする（Error Prone のほかのチェックは残す）。仕組みのビルドと同じ扱い。
tasks.named<JavaCompile>("compileTestJava") {
    options.errorprone.errorproneArgs.add("-Xep:NullAway:OFF")
}

// 実行可能 JAR の名前を固定する（java -jar build/libs/cli-sample.jar で起動する）。
tasks.bootJar {
    archiveFileName = "${project.name}.jar"
}

// 実行可能 JAR だけを作る（plain の JAR は作らない）。
tasks.jar {
    enabled = false
}
