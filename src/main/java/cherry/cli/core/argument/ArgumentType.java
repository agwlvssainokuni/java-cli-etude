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

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * 引数の値の型。コマンドラインの文字列を、型 {@code T} の値に変換する（{@link #parse}）。
 * 逆に、値をコマンドラインでの書き方の文字列にする（{@link #format}。省略時の値を使い方と開始のログに出すのに使う）。
 *
 * <p>変換できない値（変換の関数が実行時例外を投げた場合）は、{@link ArgumentSpec#parse} が
 * {@link ArgumentException} にする。独自の型は {@link #of(String, Function)} または
 * {@link #of(String, Function, Function)} で作る。
 *
 * @param <T> 値の型
 */
public final class ArgumentType<T> {

    /** 文字列（そのまま）。 */
    public static final ArgumentType<String> STRING = of("文字列", s -> s);

    /** 整数（{@link Integer#parseInt}）。 */
    public static final ArgumentType<Integer> INTEGER = of("整数", Integer::valueOf);

    /** 整数（{@link Long#parseLong}）。 */
    public static final ArgumentType<Long> LONG = of("整数", Long::valueOf);

    /** 10 進数（{@link BigDecimal#BigDecimal(String)}）。指数表記にせずに書く（{@link BigDecimal#toPlainString}）。 */
    public static final ArgumentType<BigDecimal> DECIMAL = of("10進数", BigDecimal::new, BigDecimal::toPlainString);

    /** 真偽値（{@code true} または {@code false}。大文字と小文字を区別しない）。 */
    public static final ArgumentType<Boolean> BOOLEAN = of("true|false", ArgumentType::parseBoolean);

    /** 日付（ISO 8601 の {@code yyyy-MM-dd}）。 */
    public static final ArgumentType<LocalDate> DATE = of("yyyy-MM-dd", LocalDate::parse);

    /** 日時（ISO 8601 の {@code yyyy-MM-ddTHH:mm:ss}）。 */
    public static final ArgumentType<LocalDateTime> DATE_TIME = of("yyyy-MM-ddTHH:mm:ss", LocalDateTime::parse);

    /** 文字コード（{@link Charset#forName}）。正規名で書く（{@link Charset#name()}）。 */
    public static final ArgumentType<Charset> CHARSET = of("文字コード", Charset::forName, Charset::name);

    /** 列挙型の型。{@link Arguments#getEnum} で型を照合できるよう、列挙型ごとに 1 つにする。 */
    private static final ClassValue<ArgumentType<?>> ENUM_TYPES = new ClassValue<>() {
        @Override
        @SuppressWarnings({"unchecked", "rawtypes"}) // enumOf からは列挙型のクラスだけが渡される
        protected ArgumentType<?> computeValue(Class<?> type) {
            return createEnumType((Class) type);
        }
    };

    private final String displayName;
    private final Function<String, ? extends T> parser;
    private final Function<? super T, String> formatter;

    private ArgumentType(
            String displayName, Function<String, ? extends T> parser, Function<? super T, String> formatter) {
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    /**
     * 独自の型を作る。
     *
     * @param <T> 値の型
     * @param displayName 使い方の表示とエラーのメッセージに出す型の名前
     * @param parser 文字列を値に変換する関数。変換できなければ実行時例外を投げる。{@code null} を返してはならない（返した場合はプログラムの誤りとして扱う）
     * @return 型
     */
    public static <T> ArgumentType<T> of(String displayName, Function<String, ? extends T> parser) {
        return of(displayName, parser, String::valueOf);
    }

    /**
     * 値の書き方を指定して、独自の型を作る。{@code formatter} が返す文字列は、{@code parser} で読めるようにする。
     *
     * @param <T> 値の型
     * @param displayName 使い方の表示とエラーのメッセージに出す型の名前
     * @param parser 文字列を値に変換する関数。変換できなければ実行時例外を投げる。{@code null} を返してはならない（返した場合はプログラムの誤りとして扱う）
     * @param formatter 値をコマンドラインでの書き方の文字列にする関数
     * @return 型
     */
    public static <T> ArgumentType<T> of(
            String displayName, Function<String, ? extends T> parser, Function<? super T, String> formatter) {
        return new ArgumentType<>(displayName, parser, formatter);
    }

    /**
     * 列挙型の型を作る。定数名と比べ、大文字と小文字およびハイフンとアンダースコアを区別しない
     * （{@code dry-run} は {@code DRY_RUN} になる）。値は、定数名を小文字の kebab-case にして書く
     * （{@code DRY_RUN} は {@code dry-run}）。同じ列挙型には、いつも同じインスタンスを返す。
     *
     * @param <E> 列挙型
     * @param enumType 列挙型のクラス
     * @return 型
     */
    public static <E extends Enum<E>> ArgumentType<E> enumOf(Class<E> enumType) {
        @SuppressWarnings("unchecked") // ENUM_TYPES は、列挙型のクラスごとに、その列挙型の型を持つ
        ArgumentType<E> type = (ArgumentType<E>) ENUM_TYPES.get(enumType);
        return type;
    }

    private static <E extends Enum<E>> ArgumentType<E> createEnumType(Class<E> enumType) {
        E[] constants = enumType.getEnumConstants();
        String choices = Arrays.stream(constants).map(ArgumentType::kebabCase).collect(Collectors.joining("|"));
        return of(choices, s -> {
            String normalized = s.replace('-', '_');
            for (E constant : constants) {
                if (constant.name().equalsIgnoreCase(normalized)) {
                    return constant;
                }
            }
            throw new IllegalArgumentException("選択肢にない値です: " + s);
        }, ArgumentType::kebabCase);
    }

    private static String kebabCase(Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /**
     * 型の名前を返す。
     *
     * @return 型の名前
     */
    public String displayName() {
        return displayName;
    }

    /**
     * 文字列を値に変換する。
     *
     * @param raw コマンドラインの文字列
     * @return 値
     * @throws IllegalStateException 変換の関数が {@code null} を返した場合（プログラムの誤り）
     * @throws RuntimeException 変換できない場合（変換の関数が投げた例外）
     */
    public T parse(String raw) {
        T value = apply(raw);
        if (value == null) {
            throw nullResult();
        }
        return value;
    }

    /**
     * 変換の関数をそのまま呼ぶ（{@code null} の検査をしない）。解析では、変換できない値（関数の例外）と、
     * プログラムの誤り（{@code null}）を分けるために使う。
     *
     * @param raw コマンドラインの文字列
     * @return 変換の関数の結果
     * @throws RuntimeException 変換できない場合（変換の関数が投げた例外）
     */
    // 変換の関数は null を返してはならないが、@NullMarked でない利用側のコードからは実行時に null が返りうる。
    // その null を検出するため、戻り値はわざと @Nullable にしている（IDE の「常に null 以外」の推論は誤検知）。
    @SuppressWarnings("DataFlowIssue")
    @Nullable T apply(String raw) {
        return parser.apply(raw);
    }

    /**
     * 変換の関数が {@code null} を返したことを表す例外を作る。
     *
     * @return 例外
     */
    IllegalStateException nullResult() {
        return new IllegalStateException("型 " + displayName + " の変換の関数が null を返しました（null を返してはならない）");
    }

    /**
     * 値を、コマンドラインでの書き方の文字列にする。
     *
     * @param value 値
     * @return 文字列（{@link #parse} で読める）
     */
    public String format(T value) {
        return formatter.apply(value);
    }

    private static Boolean parseBoolean(String s) {
        if (s.equalsIgnoreCase("true")) {
            return Boolean.TRUE;
        }
        if (s.equalsIgnoreCase("false")) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("true または false ではありません: " + s);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
