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

package cherry.cli.core.argument;

import static cherry.cli.core.argument.TestArguments.DATE;
import static cherry.cli.core.argument.TestArguments.ENCODING;
import static cherry.cli.core.argument.TestArguments.FILE;
import static cherry.cli.core.argument.TestArguments.FORCE;
import static cherry.cli.core.argument.TestArguments.LIMIT;
import static cherry.cli.core.argument.TestArguments.MODE;
import static cherry.cli.core.argument.TestArguments.OUTPUT;
import static cherry.cli.core.argument.TestArguments.standardSpec;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import cherry.cli.core.argument.TestArguments.Mode;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 引数の解析：型の変換、省略時の値、誤りとその報告の順、記録（{@code asMap()}）。 */
class ArgumentParserTest {

    private final ArgumentSpec spec = standardSpec();

    @Test
    void parsesTypedValuesAndFillsDefaults() throws ArgumentException {
        Arguments args = spec.parse(List.of("file=a=b.txt", "limit=10", "date=2026-12-12", "force=TRUE",
                "mode=dry-run", "encoding=Shift_JIS"));
        assertThat(args.get(FILE)).isEqualTo("a=b.txt");
        assertThat(args.find(OUTPUT)).isEmpty();
        assertThat(args.get(LIMIT)).isEqualTo(10);
        assertThat(args.get(DATE)).isEqualTo(LocalDate.of(2026, 12, 12));
        assertThat(args.get(FORCE)).isTrue();
        assertThat(args.get(MODE)).isEqualTo(Mode.DRY_RUN);
        assertThat(args.get(ENCODING)).isEqualTo(Charset.forName("Shift_JIS"));
    }

    @Test
    void fillsDefaults() throws ArgumentException {
        Arguments args = spec.parse(List.of("file="));
        assertThat(args.get(FILE)).isEmpty();
        assertThat(args.get(ENCODING)).isEqualTo(StandardCharsets.UTF_8);
        assertThat(args.get(FORCE)).isFalse();
        assertThat(args.get(MODE)).isEqualTo(Mode.FULL);
        assertThat(args.find(LIMIT)).isEmpty();
        assertThat(args.asMap()).containsOnlyKeys("file", "encoding", "force", "mode")
                .containsEntry("encoding", "UTF-8").containsEntry("mode", "full");
    }

    @Test
    void rejectsUnconvertibleValues() {
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "limit=ten")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 limit の値を 整数 として解釈できません: ten");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "date=2026/12/12")))
                .hasMessageContaining("yyyy-MM-dd");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "force=yes"))).hasMessageContaining("true|false");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "mode=partial"))).hasMessageContaining("full|dry-run");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "encoding=no-such-charset")))
                .hasMessageContaining("文字コード");
    }

    @Test
    void rejectsMalformed() {
        assertThatThrownBy(() -> spec.parse(List.of("file"))).isInstanceOf(ArgumentException.class)
                .hasMessageContaining("name=value");
        assertThatThrownBy(() -> spec.parse(List.of("=x"))).isInstanceOf(ArgumentException.class);
    }

    @Test
    void rejectsUnknownDuplicateAndMissing() {
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "foo=1"))).hasMessageContaining("未定義の引数です: foo");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "file=b"))).hasMessageContaining("重複");
        assertThatThrownBy(() -> spec.parse(List.of())).hasMessageContaining("必須の引数がありません: file");
    }

    @Test
    void reportsFirstErrorInArgumentOrderThenMissing() {
        assertThatThrownBy(() -> spec.parse(List.of("foo=1", "limit=ten")))
                .hasMessage("未定義の引数です: foo");
        assertThatThrownBy(() -> spec.parse(List.of("limit=ten", "foo=1")))
                .hasMessage("引数 limit の値を 整数 として解釈できません: ten");
        assertThatThrownBy(() -> spec.parse(List.of("limit=ten")))
                .hasMessage("引数 limit の値を 整数 として解釈できません: ten");
        assertThatThrownBy(() -> spec.parse(List.of("foo=1")))
                .hasMessage("未定義の引数です: foo");
    }

    @Test
    void reportsAllMissingRequiredInDefinitionOrder() {
        ArgumentSpec required = ArgumentSpec.builder()
                .string("a", "").integer("b", "").string("c", "").optional().string("d", "").build();
        assertThatThrownBy(() -> required.parse(List.of("c=x")))
                .isInstanceOf(ArgumentException.class).hasMessage("必須の引数がありません: a, b, d");
        assertThatThrownBy(() -> required.parse(List.of("d=x", "a=y")))
                .isInstanceOf(ArgumentException.class).hasMessage("必須の引数がありません: b");
    }

    @Test
    void asMapListsSpecifiedInGivenOrderThenDefaults() throws ArgumentException {
        Map<String, String> map = ArgumentSpec.builder()
                .string("a", "A", "").string("b", "").string("c", "C", "").string("d", "").build()
                .parse(List.of("d=4", "b=2")).asMap();
        assertThat(map).containsExactly(entry("d", "4"), entry("b", "2"), entry("a", "A"), entry("c", "C"));
        assertThatThrownBy(() -> map.put("x", "y")).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"DRY_RUN", "Dry-Run", "dry_run", "DRY-RUN"})
    void enumIgnoresCaseAndSeparator(String raw) throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().enumeration("mode", Mode.class, "").build();
        assertThat(spec.parse(List.of("mode=" + raw)).getEnum("mode", Mode.class)).isEqualTo(Mode.DRY_RUN);
    }
}
