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

package cherry.cli.core;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SubCommandNamesTest {

    @ParameterizedTest
    @CsvSource({"hello,Hello", "count-lines,CountLines", "export-v2,ExportV2", "a-b-c,ABC", "x1,X1"})
    void convertsBothWays(String subcommand, String beanName) {
        assertThat(SubCommandNames.toBeanName(subcommand)).hasValue(beanName);
        if (!subcommand.equals("a-b-c")) {
            assertThat(SubCommandNames.toSubcommand(beanName)).hasValue(subcommand);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Hello", "count_lines", "count--lines", "-count", "count-", "1st", "count-Lines"})
    void rejectsNonKebabCase(String subcommand) {
        assertThat(SubCommandNames.toBeanName(subcommand)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"hello", "subCommandRunner", "Count_Lines", ""})
    void rejectsNonPascalCase(String beanName) {
        assertThat(SubCommandNames.toSubcommand(beanName)).isEmpty();
    }
}
