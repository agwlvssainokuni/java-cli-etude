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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/** {@link ArgumentSpec} のビルダー（{@link ArgumentSpec#builder()} で得る）。引数は加えた順に使い方に出す。 */
public final class ArgumentSpecBuilder {

    private final Map<String, Argument<?>> arguments = new LinkedHashMap<>();
    private @Nullable Argument<?> last;

    ArgumentSpecBuilder() {
    }

    /**
     * 引数の定義を加える。
     *
     * @param argument 引数の定義
     * @return このビルダー
     * @throws IllegalArgumentException 同じ名前の引数が既にある場合、{@value ArgumentSpec#RUN_NAME} を
     *     {@link #runName(String)} 以外で加えた場合、{@value ArgumentSpec#DRY_RUN} を {@link #dryRun(String)} 以外で加えた場合
     */
    public ArgumentSpecBuilder add(Argument<?> argument) {
        if (argument.name().equals(ArgumentSpec.RUN_NAME) && argument.type() != ArgumentSpec.RUN_NAME_TYPE) {
            throw new IllegalArgumentException(ArgumentSpec.RUN_NAME + " は実行識別名のために予約しています。runName(...) で宣言してください");
        }
        if (argument.name().equals(ArgumentSpec.DRY_RUN) && argument.type() != ArgumentType.DRY_RUN_FLAG) {
            throw new IllegalArgumentException(ArgumentSpec.DRY_RUN + " は試しに動かす指定のために予約しています。dryRun(...) で宣言してください");
        }
        if (arguments.putIfAbsent(argument.name(), argument) != null) {
            throw new IllegalArgumentException("引数名が重複しています: " + argument.name());
        }
        last = argument;
        return this;
    }

    /**
     * 必須の引数を、型を指定して加える（独自の型に使う）。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型
     * @param description 説明
     * @return このビルダー
     */
    public <T> ArgumentSpecBuilder argument(String name, ArgumentType<T> type, String description) {
        return add(Argument.required(name, type, description));
    }

    /**
     * 任意の引数（省略時は {@code defaultValue}）を、型を指定して加える（独自の型に使う）。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public <T> ArgumentSpecBuilder argument(String name, ArgumentType<T> type, T defaultValue, String description) {
        return add(Argument.optional(name, type, defaultValue, description));
    }

    /**
     * 試しに動かす指定（{@code dry-run=true}）を受け取ると宣言する。任意の引数で、省略時は {@code false}。
     *
     * <p>値は {@link cherry.cli.core.CommandContext#dryRun()} で取り出す。{@code true} のとき、サブコマンドは書き込みなどの
     * 副作用を起こさずに、何をするかだけを確かめる（何をしないかは、サブコマンドが決める）。
     * 開始のログは「サブコマンドを開始します（dry-run）」になる。
     *
     * @param description 説明
     * @return このビルダー
     * @throws IllegalArgumentException 既に宣言している場合
     */
    public ArgumentSpecBuilder dryRun(String description) {
        return add(Argument.optional(ArgumentSpec.DRY_RUN, ArgumentType.DRY_RUN_FLAG, Boolean.FALSE, description));
    }

    /**
     * 実行識別名（{@code run-name=...}）を、必須の引数として受け取ると宣言する。
     * 直後に {@link #optional()} を呼ぶと任意になる（省略した場合は実行識別名を束縛しない）。
     *
     * <p>値は {@link cherry.cli.core.CommandContext#runName()} で取り出す。実行中は基盤の {@code ExecutionContext.RUN_NAME} に
     * 束縛するので、{@code FileSpaceManager#currentRunSpace()} で実行領域を使える。
     * 空文字と {@code /} を含む値は、引数の誤りにする。
     *
     * @param description 説明
     * @return このビルダー
     * @throws IllegalArgumentException 既に宣言している場合
     */
    public ArgumentSpecBuilder runName(String description) {
        return add(Argument.required(ArgumentSpec.RUN_NAME, ArgumentSpec.RUN_NAME_TYPE, description));
    }

    /**
     * 直前に加えた必須の引数を、任意（省略時は値なし）にする。
     *
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数が必須でない場合
     */
    public ArgumentSpecBuilder optional() {
        Argument<?> argument = last;
        if (argument == null) {
            throw new IllegalStateException("optional() の前に引数を加えてください");
        }
        if (!argument.required()) {
            throw new IllegalStateException("必須の引数だけを optional() で任意にできます: " + argument.name());
        }
        Argument<?> optional = withoutRequired(argument);
        arguments.put(optional.name(), optional);
        last = optional;
        return this;
    }

    private static <T> Argument<T> withoutRequired(Argument<T> argument) {
        return new Argument<>(argument.name(), argument.type(), false, null, argument.description(),
                argument.sensitive(), argument.constraints());
    }

    /**
     * 直前に加えた整数・10 進数の引数に、下限（その値を含む）を付ける。下限より小さい値は、引数の誤りになる。
     *
     * @param minimum 下限
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数が整数・10 進数でない場合
     * @throws IllegalArgumentException 省略時の値が下限より小さい場合
     */
    public ArgumentSpecBuilder min(long minimum) {
        return constrainNumber("min()", minimum + " 以上", value -> value.compareTo(BigDecimal.valueOf(minimum)) >= 0);
    }

    /**
     * 直前に加えた整数・10 進数の引数に、上限（その値を含む）を付ける。上限より大きい値は、引数の誤りになる。
     *
     * @param maximum 上限
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数が整数・10 進数でない場合
     * @throws IllegalArgumentException 省略時の値が上限より大きい場合
     */
    public ArgumentSpecBuilder max(long maximum) {
        return constrainNumber("max()", maximum + " 以下", value -> value.compareTo(BigDecimal.valueOf(maximum)) <= 0);
    }

    /**
     * 直前に加えた文字列の引数に、形（正規表現。値の全体が一致する）を付ける。一致しない値は、引数の誤りになる。
     *
     * @param regex 正規表現
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数が文字列でない場合
     * @throws IllegalArgumentException 省略時の値が一致しない場合
     */
    public ArgumentSpecBuilder matches(String regex) {
        Pattern pattern = Pattern.compile(regex);
        Argument<?> argument = lastFor("matches()");
        if (argument.type() != ArgumentType.STRING) {
            throw new IllegalStateException("matches() は文字列の引数だけに付けられます: " + argument.name());
        }
        return replaceLast(constrain(argument, "形 " + regex,
                value -> pattern.matcher((String) value).matches()));
    }

    /**
     * 直前に加えたリストの引数に、要素の数の下限（その数を含む）を付ける。要素が少ない値は、引数の誤りになる。
     *
     * @param minimum 要素の数の下限
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数がリストでない場合
     * @throws IllegalArgumentException 省略時の値の要素が少ない場合
     */
    public ArgumentSpecBuilder minSize(int minimum) {
        return constrainList("minSize()", "要素 " + minimum + " 個以上", size -> size >= minimum);
    }

    /**
     * 直前に加えたリストの引数に、要素の数の上限（その数を含む）を付ける。要素が多い値は、引数の誤りになる。
     *
     * @param maximum 要素の数の上限
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数がリストでない場合
     * @throws IllegalArgumentException 省略時の値の要素が多い場合
     */
    public ArgumentSpecBuilder maxSize(int maximum) {
        return constrainList("maxSize()", "要素 " + maximum + " 個以下", size -> size <= maximum);
    }

    private ArgumentSpecBuilder constrainList(String method, String description, IntPredicate test) {
        Argument<?> argument = lastFor(method);
        if (!argument.type().isList()) {
            throw new IllegalStateException(method + " はリストの引数だけに付けられます: " + argument.name());
        }
        return replaceLast(constrain(argument, description, value -> test.test(((List<?>) value).size())));
    }

    private ArgumentSpecBuilder constrainNumber(String method, String description, Predicate<BigDecimal> test) {
        Argument<?> argument = lastFor(method);
        ArgumentType<?> type = argument.type();
        if (type != ArgumentType.INTEGER && type != ArgumentType.LONG && type != ArgumentType.DECIMAL) {
            throw new IllegalStateException(method + " は整数・10 進数の引数だけに付けられます: " + argument.name());
        }
        return replaceLast(constrain(argument, description, value -> test.test(new BigDecimal(value.toString()))));
    }

    private Argument<?> lastFor(String method) {
        Argument<?> argument = last;
        if (argument == null) {
            throw new IllegalStateException(method + " の前に引数を加えてください");
        }
        return argument;
    }

    private ArgumentSpecBuilder replaceLast(Argument<?> argument) {
        arguments.put(argument.name(), argument);
        last = argument;
        return this;
    }

    private static <T> Argument<T> constrain(Argument<T> argument, String description, Predicate<Object> test) {
        return argument.withConstraint(description, test);
    }

    /**
     * 直前に加えた引数を、秘密の値（パスワード・トークンなど）として扱う。{@link #optional()} の前でも後でもよい。
     *
     * <p>秘密の値は、記録（{@link Arguments#asMap()}・開始のログ）、解析の誤りのメッセージ、使い方の省略時の値に出さず、
     * {@value Argument#MASKED} にする。取り出す値（{@link Arguments#getString(String)} など）は、指定した値のまま。
     *
     * @return このビルダー
     * @throws IllegalStateException 直前に引数を加えていない場合
     */
    public ArgumentSpecBuilder sensitive() {
        Argument<?> argument = last;
        if (argument == null) {
            throw new IllegalStateException("sensitive() の前に引数を加えてください");
        }
        Argument<?> sensitive = argument.asSensitive();
        arguments.put(sensitive.name(), sensitive);
        last = sensitive;
        return this;
    }

    /**
     * 文字列の必須の引数を加える（{@link ArgumentType#STRING}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder string(String name, String description) {
        return argument(name, ArgumentType.STRING, description);
    }

    /**
     * 文字列の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#STRING}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder string(String name, String defaultValue, String description) {
        return argument(name, ArgumentType.STRING, defaultValue, description);
    }

    /**
     * 整数（int）の必須の引数を加える（{@link ArgumentType#INTEGER}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder integer(String name, String description) {
        return argument(name, ArgumentType.INTEGER, description);
    }

    /**
     * 整数（int）の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#INTEGER}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder integer(String name, Integer defaultValue, String description) {
        return argument(name, ArgumentType.INTEGER, defaultValue, description);
    }

    /**
     * 整数（long）の必須の引数を加える（{@link ArgumentType#LONG}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder longValue(String name, String description) {
        return argument(name, ArgumentType.LONG, description);
    }

    /**
     * 整数（long）の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#LONG}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder longValue(String name, Long defaultValue, String description) {
        return argument(name, ArgumentType.LONG, defaultValue, description);
    }

    /**
     * 10 進数の必須の引数を加える（{@link ArgumentType#DECIMAL}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder decimal(String name, String description) {
        return argument(name, ArgumentType.DECIMAL, description);
    }

    /**
     * 10 進数の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#DECIMAL}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder decimal(String name, BigDecimal defaultValue, String description) {
        return argument(name, ArgumentType.DECIMAL, defaultValue, description);
    }

    /**
     * 真偽値の必須の引数を加える（{@link ArgumentType#BOOLEAN}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder bool(String name, String description) {
        return argument(name, ArgumentType.BOOLEAN, description);
    }

    /**
     * 真偽値の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#BOOLEAN}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder bool(String name, Boolean defaultValue, String description) {
        return argument(name, ArgumentType.BOOLEAN, defaultValue, description);
    }

    /**
     * 日付の必須の引数を加える（{@link ArgumentType#DATE}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder date(String name, String description) {
        return argument(name, ArgumentType.DATE, description);
    }

    /**
     * 日付の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#DATE}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder date(String name, LocalDate defaultValue, String description) {
        return argument(name, ArgumentType.DATE, defaultValue, description);
    }

    /**
     * 日時の必須の引数を加える（{@link ArgumentType#DATE_TIME}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder dateTime(String name, String description) {
        return argument(name, ArgumentType.DATE_TIME, description);
    }

    /**
     * 日時の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#DATE_TIME}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder dateTime(String name, LocalDateTime defaultValue, String description) {
        return argument(name, ArgumentType.DATE_TIME, defaultValue, description);
    }

    /**
     * 文字コードの必須の引数を加える（{@link ArgumentType#CHARSET}）。
     *
     * @param name 引数名
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder charset(String name, String description) {
        return argument(name, ArgumentType.CHARSET, description);
    }

    /**
     * 文字コードの任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#CHARSET}）。
     *
     * @param name 引数名
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public ArgumentSpecBuilder charset(String name, Charset defaultValue, String description) {
        return argument(name, ArgumentType.CHARSET, defaultValue, description);
    }

    /**
     * 列挙型の必須の引数を加える（{@link ArgumentType#enumOf}）。
     *
     * @param <E> 列挙型
     * @param name 引数名
     * @param enumType 列挙型のクラス
     * @param description 説明
     * @return このビルダー
     */
    public <E extends Enum<E>> ArgumentSpecBuilder enumeration(String name, Class<E> enumType, String description) {
        return argument(name, ArgumentType.enumOf(enumType), description);
    }

    /**
     * 列挙型の任意の引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#enumOf}）。
     *
     * @param <E> 列挙型
     * @param name 引数名
     * @param enumType 列挙型のクラス
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public <E extends Enum<E>> ArgumentSpecBuilder enumeration(
            String name, Class<E> enumType, E defaultValue, String description) {
        return argument(name, ArgumentType.enumOf(enumType), defaultValue, description);
    }

    /**
     * 必須のリストの引数を加える（{@link ArgumentType#listOf}。値は要素をカンマ区切りで書く）。
     *
     * @param <E> 要素の型
     * @param name 引数名
     * @param element 要素の型
     * @param description 説明
     * @return このビルダー
     */
    public <E> ArgumentSpecBuilder list(String name, ArgumentType<E> element, String description) {
        return argument(name, ArgumentType.listOf(element), description);
    }

    /**
     * 任意のリストの引数（省略時は {@code defaultValue}）を加える（{@link ArgumentType#listOf}）。
     *
     * @param <E> 要素の型
     * @param name 引数名
     * @param element 要素の型
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return このビルダー
     */
    public <E> ArgumentSpecBuilder list(String name, ArgumentType<E> element, List<E> defaultValue, String description) {
        return argument(name, ArgumentType.listOf(element), List.copyOf(defaultValue), description);
    }

    /**
     * 仕様を作る。ビルダーはその後も使えるが、作った仕様には影響しない。
     *
     * @return 引数の仕様
     */
    public ArgumentSpec build() {
        return ArgumentSpec.from(arguments);
    }
}
