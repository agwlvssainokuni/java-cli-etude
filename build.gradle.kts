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

// CLI の仕組みは、アプリケーションが依存するライブラリ（実行可能 JAR は作らない）。
// Spring Boot のプラグインは、BOM の座標（SpringBootPlugin.BOM_COORDINATES）を使うためだけに読み込む。
plugins {
    `java-library`
    `java-test-fixtures`
    id("org.springframework.boot") version "4.2.0" apply false
    id("net.ltgt.errorprone") version "5.2.0"
    id("com.diffplug.spotless") version "8.12.0"
    jacoco
}

group = "cherry.cli"
version = "0.0.0"

// 配布物には、本体と testFixtures の jar に加えて、ソースと Javadoc の jar も含める（IDE で参照するため）。基盤と同じ。
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
    withJavadocJar()
}

// assemble は testFixtures の jar を作らないので、配布物として作るように加える。
tasks.assemble {
    dependsOn(tasks.named("testFixturesJar"))
}

repositories {
    mavenCentral()
}

// 依存の版は Spring Boot の BOM（Gradle の platform）でそろえ、利用側にも同じ BOM を渡す。
// Spring Boot と基盤の型を公開の API（CliLauncher・CommandContext など）で使うので、api で利用側にも渡す。
// Web は使わないので spring-boot-starter だけを入れる。
dependencies {
    api(platform(SpringBootPlugin.BOM_COORDINATES))
    api("org.springframework.boot:spring-boot-starter")
    api("cherry.filespace:java-file-space-manager")

    // ArchUnit は testFixtures（利用側に配るルール）でのみ使い、本体の実行時の依存には入れない。
    testFixturesApi("com.tngtech.archunit:archunit-junit5:1.5.1")

    errorprone("com.google.errorprone:error_prone_core:2.53.0")
    errorprone("com.uber.nullaway:nullaway:0.14.4")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation(testFixtures("cherry.filespace:java-file-space-manager"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// NullAway の設定（Error Prone の引数の列）。基盤と同じ値を使う。
val nullAwayArgs = listOf(
    "-Xep:NullAway:ERROR",
    "-XepOpt:NullAway:OnlyNullMarked=true",
    "-XepOpt:NullAway:JSpecifyMode=true",
)

tasks.test {
    useJUnitPlatform()

    // カバレッジの計測の仕掛けは、この CLI のクラス（cherry.cli とサブパッケージ）だけに入れる。
    extensions.configure<JacocoTaskExtension> {
        includes = listOf("cherry.cli.*")
    }
    // テストのあと（失敗したときも含む）に、カバレッジの報告を作る。
    finalizedBy(tasks.jacocoTestReport)
}

// カバレッジの計測。Gradle の既定の版は Java 25 のクラスファイルに対応しない恐れがあるので、版を固定する。
jacoco {
    toolVersion = "0.8.16"
}

// カバレッジの報告。対象は本体（main）のクラスだけ（既定）、形式は HTML と XML。
// 下限の検査（jacocoTestCoverageVerification）は設定しない。
tasks.jacocoTestReport {
    reports {
        html.required = true
        xml.required = true
        csv.required = false
    }
}

// Javadoc は日本語で書いているので、ソースと出力の文字コードを UTF-8 にそろえる。
// 警告（Javadoc の書き漏れなど）もビルドの失敗にする（-Xwerror）。
tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        docEncoding = "UTF-8"
        charSet = "UTF-8"
        addBooleanOption("Xwerror", true)
    }
}

// -Xlint:all -Werror により、Error Prone の警告もビルドの失敗になる。
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror", "-parameters"))
}

// ライセンスヘッダ（LICENSE の付録の定型文）。基盤の build.gradle.kts と同じ文面を使う。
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

// testFixtures と test では、NullAway だけを無効にする（Error Prone のほかのチェックは残す）。基盤と同じ扱い。
listOf("compileTestFixturesJava", "compileTestJava").forEach { name ->
    tasks.named<JavaCompile>(name) {
        options.errorprone.errorproneArgs.add("-Xep:NullAway:OFF")
    }
}
