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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArgumentSpecTest {

    enum Mode { FULL, DRY_RUN }

    static final Argument<String> FILE = Argument.required("file", ArgumentType.STRING, "入力");
    static final Argument<String> OUTPUT = Argument.optional("output", ArgumentType.STRING, "出力");
    static final Argument<Charset> ENCODING =
            Argument.optional("encoding", ArgumentType.CHARSET, StandardCharsets.UTF_8, "文字コード");
    static final Argument<Integer> LIMIT = Argument.optional("limit", ArgumentType.INTEGER, "上限");
    static final Argument<LocalDate> DATE = Argument.optional("date", ArgumentType.DATE, "基準日");
    static final Argument<Boolean> FORCE = Argument.optional("force", ArgumentType.BOOLEAN, false, "強制");
    static final Argument<Mode> MODE = Argument.optional("mode", ArgumentType.enumOf(Mode.class), Mode.FULL, "モード");

    private final ArgumentSpec spec = ArgumentSpec.of(FILE, OUTPUT, ENCODING, LIMIT, DATE, FORCE, MODE);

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
                .containsEntry("encoding", "UTF-8").containsEntry("mode", "FULL");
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
    void rejectsUndeclaredLookup() throws ArgumentException {
        Arguments args = spec.parse(List.of("file=a"));
        Argument<String> other = Argument.optional("other", ArgumentType.STRING, "");
        Argument<Integer> sameNameOtherType = Argument.required("file", ArgumentType.INTEGER, "入力");
        assertThatThrownBy(() -> args.find(other)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.find(sameNameOtherType)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.get(OUTPUT)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsBadDefinitions() {
        assertThatThrownBy(() -> ArgumentSpec.of(FILE, Argument.optional("file", ArgumentType.STRING, "")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Argument<>("a", ArgumentType.STRING, true, "x", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Argument.optional("--a", ArgumentType.STRING, ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buildsWithBuilder() throws ArgumentException {
        ArgumentSpec.Builder builder = ArgumentSpec.builder().add(FILE).add(LIMIT);
        ArgumentSpec built = builder.build();
        builder.add(OUTPUT);
        assertThat(built.arguments()).containsExactly(FILE, LIMIT);
        assertThat(builder.build().arguments()).containsExactly(FILE, LIMIT, OUTPUT);
        assertThat(built.parse(List.of("file=a", "limit=3")).get(LIMIT)).isEqualTo(3);
        assertThat(ArgumentSpec.builder().build()).isSameAs(ArgumentSpec.none());
        assertThatThrownBy(() -> ArgumentSpec.builder().add(FILE).add(Argument.optional("file", ArgumentType.STRING, "")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("重複");
    }

    @Test
    void customType() throws ArgumentException {
        Argument<Integer> port = Argument.required("port", ArgumentType.of("ポート番号", s -> {
            int value = Integer.parseInt(s);
            if (value < 1 || value > 65535) {
                throw new IllegalArgumentException("範囲外");
            }
            return value;
        }), "ポート");
        ArgumentSpec custom = ArgumentSpec.of(port);
        assertThat(custom.parse(List.of("port=8080")).get(port)).isEqualTo(8080);
        assertThatThrownBy(() -> custom.parse(List.of("port=0"))).hasMessageContaining("ポート番号");
    }
}
