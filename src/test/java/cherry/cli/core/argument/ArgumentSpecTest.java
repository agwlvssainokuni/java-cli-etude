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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    private final ArgumentSpec spec = ArgumentSpec.builder()
            .add(FILE).add(OUTPUT).add(ENCODING).add(LIMIT).add(DATE).add(FORCE).add(MODE).build();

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
        assertThatThrownBy(() -> new Argument<>("a", ArgumentType.STRING, true, "x", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Argument.optional("--a", ArgumentType.STRING, ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buildsWithBuilder() throws ArgumentException {
        ArgumentSpecBuilder builder = ArgumentSpec.builder().add(FILE).add(LIMIT);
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
    void customTypeFormatsDefaultValue() throws ArgumentException {
        ArgumentType<Integer> plain = ArgumentType.of("百分率", Integer::valueOf);
        ArgumentType<Integer> percent = ArgumentType.of("百分率", s -> Integer.valueOf(s.replace("%", "")), p -> p + "%");
        ArgumentSpec spec = ArgumentSpec.builder().argument("a", plain, 50, "").argument("b", percent, 50, "")
                .argument("c", percent, "").optional().build();
        assertThat(spec.parse(List.of()).asMap()).containsEntry("a", "50").containsEntry("b", "50%")
                .doesNotContainKey("c");
        assertThat(spec.parse(List.of("b=50%")).get("b", percent)).isEqualTo(50);
        assertThat(spec.argument("c").orElseThrow().formattedDefaultValue()).isEmpty();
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

    /**
     * 型名のメソッドと型名のゲッターの組。
     *
     * @param type 型の名前（表示用）
     * @param required 必須の形（{@code xxx(name, desc)}）
     * @param withDefault 省略時の値ありの形（{@code xxx(name, default, desc)}）
     * @param get 型名のゲッターの get の形
     * @param find 型名のゲッターの find の形
     * @param raw 正しい値の文字列
     * @param expected {@code raw} を変換した値
     * @param defaultValue 省略時の値
     * @param formattedDefault 省略時の値の、コマンドラインでの書き方
     * @param invalid 変換できない値の文字列（どんな文字列も受け付ける型では {@code null}）
     */
    record TypeCase(
            String type,
            BiFunction<ArgumentSpecBuilder, String, ArgumentSpecBuilder> required,
            BiFunction<ArgumentSpecBuilder, String, ArgumentSpecBuilder> withDefault,
            BiFunction<Arguments, String, Object> get,
            BiFunction<Arguments, String, Optional<?>> find,
            String raw,
            Object expected,
            Object defaultValue,
            String formattedDefault,
            @Nullable String invalid) {

        @Override
        public String toString() {
            return type;
        }
    }

    static Stream<TypeCase> typeCases() {
        return Stream.of(
                new TypeCase("string", (b, n) -> b.string(n, ""), (b, n) -> b.string(n, "d", ""),
                        Arguments::getString, Arguments::findString, "abc", "abc", "d", "d", null),
                new TypeCase("integer", (b, n) -> b.integer(n, ""), (b, n) -> b.integer(n, 7, ""),
                        Arguments::getInteger, Arguments::findInteger, "-12", -12, 7, "7", "1.5"),
                new TypeCase("longValue", (b, n) -> b.longValue(n, ""), (b, n) -> b.longValue(n, 7L, ""),
                        Arguments::getLong, Arguments::findLong, "10000000000", 10_000_000_000L, 7L, "7", "1e3"),
                new TypeCase("decimal", (b, n) -> b.decimal(n, ""), (b, n) -> b.decimal(n, new BigDecimal("1E+3"), ""),
                        Arguments::getDecimal, Arguments::findDecimal, "1.50", new BigDecimal("1.50"),
                        new BigDecimal("1E+3"), "1000", "abc"),
                new TypeCase("bool", (b, n) -> b.bool(n, ""), (b, n) -> b.bool(n, true, ""),
                        Arguments::getBoolean, Arguments::findBoolean, "false", false, true, "true", "0"),
                new TypeCase("date", (b, n) -> b.date(n, ""), (b, n) -> b.date(n, LocalDate.of(2000, 1, 1), ""),
                        Arguments::getDate, Arguments::findDate, "2026-12-12", LocalDate.of(2026, 12, 12),
                        LocalDate.of(2000, 1, 1), "2000-01-01", "2026-13-01"),
                new TypeCase("dateTime", (b, n) -> b.dateTime(n, ""),
                        (b, n) -> b.dateTime(n, LocalDateTime.of(2000, 1, 1, 0, 0), ""),
                        Arguments::getDateTime, Arguments::findDateTime, "2026-12-12T09:30:00",
                        LocalDateTime.of(2026, 12, 12, 9, 30), LocalDateTime.of(2000, 1, 1, 0, 0), "2000-01-01T00:00",
                        "2026-12-12"),
                new TypeCase("charset", (b, n) -> b.charset(n, ""), (b, n) -> b.charset(n, StandardCharsets.UTF_8, ""),
                        Arguments::getCharset, Arguments::findCharset, "Shift_JIS", Charset.forName("Shift_JIS"),
                        StandardCharsets.UTF_8, "UTF-8", "no-such-charset"),
                new TypeCase("enumeration", (b, n) -> b.enumeration(n, Mode.class, ""),
                        (b, n) -> b.enumeration(n, Mode.class, Mode.DRY_RUN, ""),
                        (a, n) -> a.getEnum(n, Mode.class), (a, n) -> a.findEnum(n, Mode.class),
                        "full", Mode.FULL, Mode.DRY_RUN, "dry-run", "partial"));
    }

    static Stream<TypeCase> typeCasesWithInvalidValue() {
        return typeCases().filter(c -> c.invalid() != null);
    }

    @ParameterizedTest
    @MethodSource("typeCases")
    void typeNamedRequiredForm(TypeCase c) throws ArgumentException {
        ArgumentSpec spec = c.required().apply(ArgumentSpec.builder(), "v").build();
        assertThat(spec.argument("v").orElseThrow().required()).isTrue();
        Arguments args = spec.parse(List.of("v=" + c.raw()));
        assertThat(c.get().apply(args, "v")).isEqualTo(c.expected());
        assertThat(c.find().apply(args, "v").map(Object.class::cast)).hasValue(c.expected());
    }

    @ParameterizedTest
    @MethodSource("typeCases")
    void typeNamedDefaultForm(TypeCase c) throws ArgumentException {
        ArgumentSpec spec = c.withDefault().apply(ArgumentSpec.builder(), "v").build();
        assertThat(spec.argument("v").orElseThrow().required()).isFalse();
        Arguments args = spec.parse(List.of());
        assertThat(c.get().apply(args, "v")).isEqualTo(c.defaultValue());
        assertThat(c.find().apply(args, "v").map(Object.class::cast)).hasValue(c.defaultValue());
        // 省略時の値は、コマンドラインでの書き方で、引数の文字列（開始のログ・使い方に出す）に入る
        assertThat(spec.argument("v").orElseThrow().formattedDefaultValue()).hasValue(c.formattedDefault());
        assertThat(args.asMap()).containsEntry("v", c.formattedDefault());
        assertThat(spec.parse(List.of("v=" + c.formattedDefault())).asMap()).containsEntry("v", c.formattedDefault());
    }

    @ParameterizedTest
    @MethodSource("typeCases")
    void typeNamedOptionalForm(TypeCase c) throws ArgumentException {
        ArgumentSpec spec = c.required().apply(ArgumentSpec.builder(), "v").optional().build();
        assertThat(spec.argument("v").orElseThrow().required()).isFalse();
        assertThat(c.find().apply(spec.parse(List.of()), "v")).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("typeCasesWithInvalidValue")
    void typeNamedRejectsInvalidValue(TypeCase c) {
        ArgumentSpec spec = c.required().apply(ArgumentSpec.builder(), "v").build();
        String displayName = spec.argument("v").orElseThrow().type().displayName();
        assertThatThrownBy(() -> spec.parse(List.of("v=" + c.invalid())))
                .isInstanceOf(ArgumentException.class)
                .hasMessage("引数 v の値を " + displayName + " として解釈できません: " + c.invalid());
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
    void customType() throws ArgumentException {
        Argument<Integer> port = Argument.required("port", ArgumentType.of("ポート番号", s -> {
            int value = Integer.parseInt(s);
            if (value < 1 || value > 65535) {
                throw new IllegalArgumentException("範囲外");
            }
            return value;
        }), "ポート");
        ArgumentSpec custom = ArgumentSpec.builder().add(port).build();
        assertThat(custom.parse(List.of("port=8080")).get(port)).isEqualTo(8080);
        assertThatThrownBy(() -> custom.parse(List.of("port=0"))).hasMessageContaining("ポート番号");
    }

    @Test
    void typeNamedGetterWithoutValueFails() throws ArgumentException {
        Arguments args = ArgumentSpec.builder().string("output", "出力").optional().build().parse(List.of());
        assertThatThrownBy(() -> args.getString("output"))
                .isInstanceOf(IllegalStateException.class).hasMessage("引数に値がありません: output");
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

    @ParameterizedTest
    @ValueSource(strings = {"a", "A1", "a.b_c-1", "x-"})
    void acceptsArgumentNames(String name) throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().string(name, "").build();
        assertThat(spec.parse(List.of(name + "=v")).getString(name)).isEqualTo("v");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1st", "-a", ".a", "_a", "a b", "a=b", "引数"})
    void rejectsArgumentNames(String name) {
        assertThatThrownBy(() -> ArgumentSpec.builder().string(name, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数名が規則に合いません: " + name);
    }

    @Test
    void converterReturningNullIsProgrammingError() {
        ArgumentType<String> broken = ArgumentType.of("壊れた型", _ -> null);
        ArgumentSpec spec = ArgumentSpec.builder().argument("v", broken, "値").build();
        // 利用者の誤り（ArgumentException）ではなく、プログラムの誤り（IllegalStateException）にする
        assertThatThrownBy(() -> spec.parse(List.of("v=x")))
                .isInstanceOf(IllegalStateException.class).hasMessage("引数 v の値を変換できません")
                .cause().hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
        assertThatThrownBy(() -> broken.parse("x"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
    }

    @Test
    void masksSensitiveValuesInAsMap() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .string("user", "利用者")
                .string("token", "トークン").sensitive()
                .string("pin", "0000", "暗証番号").sensitive()
                .build();
        Arguments args = spec.parse(List.of("user=u", "token=t0k3n"));
        assertThat(args.asMap()).containsExactly(entry("user", "u"), entry("token", "***"), entry("pin", "***"));
        // 取り出す値は、指定した値・省略時の値のまま
        assertThat(args.getString("token")).isEqualTo("t0k3n");
        assertThat(args.getString("pin")).isEqualTo("0000");
    }

    @Test
    void hidesSensitiveValueInParseError() {
        ArgumentSpec spec = ArgumentSpec.builder().integer("pin", "暗証番号").sensitive().build();
        assertThatThrownBy(() -> spec.parse(List.of("pin=secret-1")))
                .isInstanceOf(ArgumentException.class)
                .hasMessage("引数 pin の値を 整数 として解釈できません（秘密の値のため表示しない）");
    }

    @Test
    void combinesSensitiveWithOptionalInEitherOrder() {
        ArgumentSpec spec = ArgumentSpec.builder()
                .string("a", "").sensitive().optional()
                .string("b", "").optional().sensitive()
                .build();
        for (String name : List.of("a", "b")) {
            Argument<?> argument = spec.argument(name).orElseThrow();
            assertThat(argument.sensitive()).as(name).isTrue();
            assertThat(argument.required()).as(name).isFalse();
        }
    }

    @Test
    void rejectsSensitiveBeforeAnyArgument() {
        assertThatThrownBy(() -> ArgumentSpec.builder().sensitive())
                .isInstanceOf(IllegalStateException.class).hasMessage("sensitive() の前に引数を加えてください");
    }

    @Test
    void constrainsNumbersWithMinAndMax() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .integer("times", 1, "回数").min(1).max(10)
                .longValue("size", "サイズ").optional().min(0)
                .decimal("rate", new BigDecimal("0.5"), "率").max(1)
                .build();
        assertThat(spec.parse(List.of("times=10", "size=0", "rate=1")).getInteger("times")).isEqualTo(10);
        assertThatThrownBy(() -> spec.parse(List.of("times=0")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 times の値が条件（1 以上）に合いません: 0");
        assertThatThrownBy(() -> spec.parse(List.of("times=11")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 times の値が条件（10 以下）に合いません: 11");
        assertThatThrownBy(() -> spec.parse(List.of("size=-1")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 size の値が条件（0 以上）に合いません: -1");
        assertThatThrownBy(() -> spec.parse(List.of("rate=1.5")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 rate の値が条件（1 以下）に合いません: 1.5");
    }

    @Test
    void constrainsStringWithPattern() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().string("code", "コード").matches("[A-Z]{3}").build();
        assertThat(spec.parse(List.of("code=ABC")).getString("code")).isEqualTo("ABC");
        // 値の全体が一致しなければならない
        assertThatThrownBy(() -> spec.parse(List.of("code=ABCD")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 code の値が条件（形 [A-Z]{3}）に合いません: ABCD");
    }

    @Test
    void constrainsWithCustomPredicate() throws ArgumentException {
        Argument<Integer> port = Argument.required("port", ArgumentType.INTEGER, "ポート")
                .withConstraint("1〜65535", p -> 1 <= p && p <= 65535);
        ArgumentSpec spec = ArgumentSpec.builder().add(port).build();
        assertThat(spec.parse(List.of("port=8080")).get(port)).isEqualTo(8080);
        assertThatThrownBy(() -> spec.parse(List.of("port=0")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 port の値が条件（1〜65535）に合いません: 0");
    }

    @Test
    void rejectsDefaultValueViolatingConstraint() {
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("times", 0, "回数").min(1))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数 times の省略時の値が条件（1 以上）に合いません");
        assertThatThrownBy(() -> Argument.optional("n", ArgumentType.INTEGER, 0, "").withConstraint("正の数", n -> n > 0))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数 n の省略時の値が条件（正の数）に合いません");
    }

    @Test
    void rejectsMisplacedConstraints() {
        assertThatThrownBy(() -> ArgumentSpec.builder().min(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("min() の前に引数を加えてください");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "").max(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("max() は整数・10 進数の引数だけに付けられます: s");
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("i", "").matches("[0-9]+"))
                .isInstanceOf(IllegalStateException.class).hasMessage("matches() は文字列の引数だけに付けられます: i");
    }

    @Test
    void keepsConstraintsWithOptionalAndSensitive() {
        ArgumentSpec spec = ArgumentSpec.builder().integer("pin", "暗証番号").min(1000).optional().sensitive().build();
        Argument<?> pin = spec.argument("pin").orElseThrow();
        assertThat(pin.constraints()).extracting(ArgumentConstraint::description).containsExactly("1000 以上");
        assertThat(pin.required()).isFalse();
        // 秘密の値は、制約の誤りのメッセージにも出さない
        assertThatThrownBy(() -> spec.parse(List.of("pin=12")))
                .isInstanceOf(ArgumentException.class)
                .hasMessage("引数 pin の値が条件（1000 以上）に合いません（秘密の値のため表示しない）");
    }

    @Test
    void parsesCommaSeparatedList() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("files", ArgumentType.STRING, "ファイル").build();
        Arguments args = spec.parse(List.of("files=a.txt,b.txt"));
        assertThat(args.getList("files", ArgumentType.STRING)).containsExactly("a.txt", "b.txt");
        assertThat(args.asMap()).containsEntry("files", "a.txt,b.txt");
        // 空の値は空のリスト、空の要素は空文字
        assertThat(spec.parse(List.of("files=")).getList("files", ArgumentType.STRING)).isEmpty();
        assertThat(spec.parse(List.of("files=a,,b")).getList("files", ArgumentType.STRING)).containsExactly("a", "", "b");
        assertThatThrownBy(() -> args.getList("files", ArgumentType.STRING).add("c"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void convertsEachListElement() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("ids", ArgumentType.INTEGER, "番号").build();
        assertThat(spec.parse(List.of("ids=1,2,3")).getList("ids", ArgumentType.INTEGER)).containsExactly(1, 2, 3);
        assertThatThrownBy(() -> spec.parse(List.of("ids=1,x")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 ids の値を 整数,... として解釈できません: 1,x");
        // 定義と違う要素の型では取り出せない
        assertThatThrownBy(() -> spec.parse(List.of("ids=1")).getList("ids", ArgumentType.STRING))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void formatsListDefaultValue() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .list("modes", ArgumentType.enumOf(Mode.class), List.of(Mode.FULL, Mode.DRY_RUN), "モード")
                .list("tags", ArgumentType.STRING, "タグ").optional()
                .build();
        Arguments args = spec.parse(List.of());
        assertThat(args.getList("modes", ArgumentType.enumOf(Mode.class))).containsExactly(Mode.FULL, Mode.DRY_RUN);
        assertThat(args.asMap()).containsEntry("modes", "full,dry-run").doesNotContainKey("tags");
        assertThat(args.findList("tags", ArgumentType.STRING)).isEmpty();
    }

    @Test
    void constrainsListSize() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("files", ArgumentType.STRING, "ファイル").minSize(1).maxSize(2).build();
        assertThat(spec.parse(List.of("files=a,b")).getList("files", ArgumentType.STRING)).hasSize(2);
        assertThatThrownBy(() -> spec.parse(List.of("files=")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 files の値が条件（要素 1 個以上）に合いません: ");
        assertThatThrownBy(() -> spec.parse(List.of("files=a,b,c")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 files の値が条件（要素 2 個以下）に合いません: a,b,c");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "").minSize(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("minSize() はリストの引数だけに付けられます: s");
    }

    @Test
    void sharesListTypePerElementType() throws ArgumentException {
        assertThat(ArgumentType.listOf(ArgumentType.STRING)).isSameAs(ArgumentType.listOf(ArgumentType.STRING));
        assertThat(ArgumentType.listOf(ArgumentType.STRING).displayName()).isEqualTo("文字列,...");
        assertThatThrownBy(() -> ArgumentType.listOf(ArgumentType.listOf(ArgumentType.STRING)))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("リストの型を要素にはできません: 文字列,...");
        // 定数で定義して、定数で取り出せる
        Argument<List<String>> files = Argument.required("files", ArgumentType.listOf(ArgumentType.STRING), "ファイル");
        assertThat(ArgumentSpec.builder().add(files).build().parse(List.of("files=x,y")).get(files)).containsExactly("x", "y");
    }

    @Test
    void listElementConverterReturningNullIsProgrammingError() {
        ArgumentType<String> broken = ArgumentType.of("壊れた型", _ -> null);
        ArgumentSpec spec = ArgumentSpec.builder().list("v", broken, "値").build();
        assertThatThrownBy(() -> spec.parse(List.of("v=x")))
                .isInstanceOf(IllegalStateException.class).isNotInstanceOf(ArgumentException.class)
                .hasMessage("引数 v の値を変換できません")
                .cause().hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
    }

    @Test
    void acceptsDryRun() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().string("file", "入力").dryRun("試しに動かす").build();
        assertThat(spec.parse(List.of("file=a")).dryRun()).isFalse();
        assertThat(spec.parse(List.of("file=a")).asMap()).containsEntry("dry-run", "false");
        assertThat(spec.parse(List.of("file=a", "dry-run=true")).dryRun()).isTrue();
        assertThat(spec.parse(List.of("file=a", "dry-run=FALSE")).dryRun()).isFalse();
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "dry-run=yes")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 dry-run の値を true|false として解釈できません: yes");

        ArgumentSpec none = ArgumentSpec.builder().string("file", "入力").build();
        assertThat(none.parse(List.of("file=a")).dryRun()).isFalse();
        assertThatThrownBy(() -> none.parse(List.of("file=a", "dry-run=true")))
                .isInstanceOf(ArgumentException.class).hasMessage("未定義の引数です: dry-run");
    }

    @Test
    void reservesDryRun() {
        assertThatThrownBy(() -> ArgumentSpec.builder().bool("dry-run", "x"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("予約").hasMessageContaining("dryRun(...)");
        assertThatThrownBy(() -> ArgumentSpec.builder().dryRun("a").dryRun("b"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数名が重複しています: dry-run");
    }

    @Test
    void rejectsNullWithNullPointerException() {
        assertThatThrownBy(() -> new Argument<>(null, ArgumentType.STRING, true, null, ""))
                .isInstanceOf(NullPointerException.class).hasMessage("name");
        assertThatThrownBy(() -> new Argument<String>("a", null, true, null, ""))
                .isInstanceOf(NullPointerException.class).hasMessage("type");
        assertThatThrownBy(() -> new Argument<>("a", ArgumentType.STRING, true, null, null))
                .isInstanceOf(NullPointerException.class).hasMessage("description");
        assertThatThrownBy(() -> Argument.optional("a", ArgumentType.STRING, (String) null, ""))
                .isInstanceOf(NullPointerException.class).hasMessage("defaultValue");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("a", (String) null, ""))
                .isInstanceOf(NullPointerException.class).hasMessage("defaultValue");
        assertThatThrownBy(() -> ArgumentType.of(null, raw -> raw))
                .isInstanceOf(NullPointerException.class).hasMessage("displayName");
        assertThatThrownBy(() -> ArgumentType.<String>of("x", null))
                .isInstanceOf(NullPointerException.class).hasMessage("parser");
        assertThatThrownBy(() -> ArgumentType.of("x", raw -> raw, null))
                .isInstanceOf(NullPointerException.class).hasMessage("formatter");
        assertThatThrownBy(() -> new ArgumentConstraint<String>(null, v -> true))
                .isInstanceOf(NullPointerException.class).hasMessage("description");
        assertThatThrownBy(() -> new ArgumentConstraint<String>("d", null))
                .isInstanceOf(NullPointerException.class).hasMessage("test");
    }

    @Test
    void matchesRejectsInvalidRegexFirst() {
        // 正規表現を最初にコンパイルするので、直前の引数がない・型が違うより先に PatternSyntaxException
        assertThatThrownBy(() -> ArgumentSpec.builder().matches("["))
                .isInstanceOf(PatternSyntaxException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("i", "").matches("["))
                .isInstanceOf(PatternSyntaxException.class);
    }
}
