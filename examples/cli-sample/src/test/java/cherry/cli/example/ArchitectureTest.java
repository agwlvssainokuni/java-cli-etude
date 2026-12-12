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

package cherry.cli.example;

import cherry.cli.core.archunit.CliArchRules;
import cherry.filespace.archunit.FileSpaceArchRules;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * 事例のクラスに、仕組みと基盤が配る ArchUnit のルールを当てる。
 *
 * <p>サブコマンドは、ファイル API を直接使わず基盤を通してファイルを扱い、仕組みの内部（実行の仕組みと設定）を使わない。
 */
@AnalyzeClasses(packages = "cherry.cli.example", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule noDirectFileAccess = FileSpaceArchRules.NO_DIRECT_FILE_ACCESS;

    @ArchTest
    static final ArchRule noInternalAccess = CliArchRules.NO_INTERNAL_ACCESS;
}
