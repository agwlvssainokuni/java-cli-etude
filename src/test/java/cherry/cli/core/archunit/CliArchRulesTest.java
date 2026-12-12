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

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.EvaluationResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class CliArchRulesTest {

    private static EvaluationResult evaluate(String packageName) {
        JavaClasses classes = new ClassFileImporter().importPackages(packageName);
        return CliArchRules.NO_INTERNAL_ACCESS.evaluate(classes);
    }

    @Test
    void allowsApiOnly() {
        assertThat(evaluate("cherry.cli.archprobe.good").hasViolation()).isFalse();
    }

    @Test
    void reportsRunnerAndConfigAccess() {
        EvaluationResult result = evaluate("cherry.cli.archprobe.bad");
        assertThat(result.hasViolation()).isTrue();
        List<String> details = result.getFailureReport().getDetails();
        assertThat(String.join("\n", details)).contains("UsesRunner").contains("SubCommandNames")
                .contains("UsesConfig").contains("CliProperties");
        assertThat(result.getFailureReport().toString()).contains("実行の仕組み（cherry.cli.core.runner）");
    }

    @Test
    void allowsEmptyTarget() {
        assertThat(evaluate("cherry.cli.archprobe.none").hasViolation()).isFalse();
    }

    @Test
    void ignoresCoreItself() {
        assertThat(evaluate("cherry.cli.core").hasViolation()).isFalse();
    }
}
