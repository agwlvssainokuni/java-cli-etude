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

package cherry.cli.core.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/**
 * CLI の仕組みを使うアプリケーションに配る ArchUnit のルール。
 *
 * <p>アプリケーションのテストで、次のように使う（{@code testImplementation(testFixtures("cherry.cli:java-cli-etude"))}）。
 * <pre>{@code
 * @AnalyzeClasses(packages = "com.example.app", importOptions = ImportOption.DoNotIncludeTests.class)
 * class CliArchTest {
 *     @ArchTest
 *     static final ArchRule noInternalAccess = CliArchRules.NO_INTERNAL_ACCESS;
 * }
 * }</pre>
 */
public final class CliArchRules {

    private CliArchRules() {
    }

    /**
     * 仕組みの外のクラス（アプリケーションのサブコマンドなど）が、実行の仕組み（{@code cherry.cli.core.runner}）と
     * 設定（{@code cherry.cli.core.config}）に依存することを禁止する。
     *
     * <p>サブコマンドが使うのは、{@code cherry.cli.core} と {@code cherry.cli.core.argument} の型だけにする。
     * 検査対象が 0 件でも失敗しない。
     */
    public static final ArchRule NO_INTERNAL_ACCESS = noClasses()
            .that().resideOutsideOfPackage("cherry.cli.core..")
            .should().dependOnClassesThat().resideInAnyPackage("cherry.cli.core.runner..", "cherry.cli.core.config..")
            .as("CLI の仕組みの外のクラスは、実行の仕組み（cherry.cli.core.runner）と設定（cherry.cli.core.config）に依存しない")
            .allowEmptyShould(true);
}
