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

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
    void buildsWithTypeNamedMethods() throws ArgumentException {
        ArgumentSpec typed = ArgumentSpec.builder()
                .string("file", "入力")
                .string("output", "出力").optional()
                .charset("encoding", StandardCharsets.UTF_8, "文字コード")
                .integer("limit", 100, "上限")
                .longValue("size", "サイズ").optional()
                .decimal("rate", new BigDecimal("0.5"), "率")
                .bool("force", false, "強制")
                .date("date", "基準日").optional()
                .dateTime("at", "時刻").optional()
                .enumeration("mode", Mode.class, Mode.FULL, "モード")
                .add(Argument.optional("extra", ArgumentType.STRING, "追加"))
                .build();

        assertThat(typed.arguments()).extracting(Argument::name)
                .containsExactly("file", "output", "encoding", "limit", "size", "rate", "force", "date", "at", "mode",
                        "extra");
        assertThat(typed.argument("file").orElseThrow().required()).isTrue();
        assertThat(typed.argument("output").orElseThrow().required()).isFalse();

        Arguments args = typed.parse(List.of("file=in.txt", "size=10000000000", "date=2026-12-12",
                "at=2026-12-12T09:30:00", "mode=dry-run", "force=true"));
        assertThat(args.getString("file")).isEqualTo("in.txt");
        assertThat(args.findString("output")).isEmpty();
        assertThat(args.getCharset("encoding")).isEqualTo(StandardCharsets.UTF_8);
        assertThat(args.getInteger("limit")).isEqualTo(100);
        assertThat(args.getLong("size")).isEqualTo(10_000_000_000L);
        assertThat(args.getDecimal("rate")).isEqualByComparingTo("0.5");
        assertThat(args.getBoolean("force")).isTrue();
        assertThat(args.getDate("date")).isEqualTo(LocalDate.of(2026, 12, 12));
        assertThat(args.getDateTime("at")).isEqualTo(LocalDateTime.of(2026, 12, 12, 9, 30));
        assertThat(args.getEnum("mode", Mode.class)).isEqualTo(Mode.DRY_RUN);
        assertThat(args.findDate("date")).hasValue(LocalDate.of(2026, 12, 12));

        assertThatThrownBy(() -> typed.parse(List.of())).hasMessageContaining("必須の引数がありません: file");
    }

    @Test
    void rejectsTypeMismatchAndUnknownNameInGetters() throws ArgumentException {
        Arguments args = ArgumentSpec.builder().string("file", "入力").integer("limit", 1, "上限").build()
                .parse(List.of("file=a"));
        assertThatThrownBy(() -> args.getInteger("file")).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("引数 file の型は 文字列 です");
        assertThatThrownBy(() -> args.getString("nothing")).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("仕様にない名前");
        assertThatThrownBy(() -> args.getEnum("limit", Mode.class)).isInstanceOf(IllegalArgumentException.class);
        assertThat(ArgumentType.enumOf(Mode.class)).isSameAs(ArgumentType.enumOf(Mode.class));
    }

    @Test
    void rejectsMisplacedOptional() {
        assertThatThrownBy(() -> ArgumentSpec.builder().optional()).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("limit", 1, "上限").optional())
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("limit");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("a", "").optional().optional())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void customTypeWithBuilder() throws ArgumentException {
        ArgumentType<Integer> percent = ArgumentType.of("百分率", Integer::valueOf);
        Arguments args = ArgumentSpec.builder().argument("p", percent, 50, "百分率").build().parse(List.of());
        assertThat(args.get("p", percent)).isEqualTo(50);
        assertThatThrownBy(() -> args.get("p", ArgumentType.INTEGER)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptsRunName() throws ArgumentException {
        ArgumentSpec required = ArgumentSpec.builder().string("file", "入力").runName("実行識別名").build();
        assertThat(required.acceptsRunName()).isTrue();
        assertThat(required.parse(List.of("file=a", "run-name=run-1")).runName()).hasValue("run-1");
        assertThatThrownBy(() -> required.parse(List.of("file=a"))).hasMessageContaining("必須の引数がありません: run-name");
        assertThatThrownBy(() -> required.parse(List.of("file=a", "run-name=a/b")))
                .hasMessageContaining("実行識別名 として解釈できません");
        assertThatThrownBy(() -> required.parse(List.of("file=a", "run-name="))).isInstanceOf(ArgumentException.class);

        ArgumentSpec optional = ArgumentSpec.builder().runName("実行識別名").optional().build();
        assertThat(optional.parse(List.of()).runName()).isEmpty();

        ArgumentSpec none = ArgumentSpec.builder().string("file", "入力").build();
        assertThat(none.acceptsRunName()).isFalse();
        assertThat(none.parse(List.of("file=a")).runName()).isEmpty();
        assertThatThrownBy(() -> none.parse(List.of("file=a", "run-name=run-1")))
                .hasMessageContaining("未定義の引数です: run-name");
    }

    @Test
    void reservesRunName() {
        assertThatThrownBy(() -> ArgumentSpec.builder().string("run-name", "x"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("予約");
        assertThatThrownBy(() -> ArgumentSpec.builder().runName("a").runName("b"))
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
