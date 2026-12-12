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

package cherry.cli;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * パッケージの依存の向き。サブコマンドを書くための型（{@code core}・{@code core.argument}）とサブコマンドは、
 * 実行の仕組み（{@code core.runner}）と設定（{@code core.config}）に依存しない。パッケージの間に循環を作らない。
 */
@AnalyzeClasses(packages = "cherry.cli", importOptions = ImportOption.DoNotIncludeTests.class)
class PackageDependencyArchTest {

    private static final String RUNNER = "cherry.cli.core.runner..";
    private static final String CONFIG = "cherry.cli.core.config..";

    @ArchTest
    static final ArchRule apiDoesNotDependOnRunnerOrConfig = noClasses()
            .that().resideInAnyPackage("cherry.cli.core", "cherry.cli.core.argument..")
            .should().dependOnClassesThat().resideInAnyPackage(RUNNER, CONFIG);

    @ArchTest
    static final ArchRule commandsDoNotDependOnRunnerOrConfig = noClasses()
            .that().resideInAPackage("cherry.cli.command..")
            .should().dependOnClassesThat().resideInAnyPackage(RUNNER, CONFIG);

    @ArchTest
    static final ArchRule configDoesNotDependOnOtherCliPackages = noClasses()
            .that().resideInAPackage(CONFIG)
            .should().dependOnClassesThat().resideInAnyPackage("cherry.cli.core", "cherry.cli.core.argument..", RUNNER,
                    "cherry.cli.command..");

    @ArchTest
    static final ArchRule noCycles = slices().matching("cherry.cli.(**)").should().beFreeOfCycles();
}
