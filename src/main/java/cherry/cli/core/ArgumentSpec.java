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

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * サブコマンドが受け取る引数の仕様。{@link Argument} の並び。
 *
 * <p>コマンドラインでは、引数を {@code name=value} の形で指定する。値は最初の {@code =} より後ろのすべて
 * （空文字や {@code =} を含んでよい）で、{@link Argument#type()} で型付きの値に変換する。
 * 次の場合は {@link ArgumentException} にする。
 * <ul>
 *   <li>{@code =} を含まない、または名前が空
 *   <li>仕様にない名前
 *   <li>同じ名前を 2 回以上指定した
 *   <li>値を型に変換できない
 *   <li>必須の引数がない
 * </ul>
 * 誤りは 1 つだけ報告する。引数を指定された順に調べて最初の誤りを報告し、必須の引数の欠落は、
 * 指定された引数に誤りがないときだけ報告する。
 */
public final class ArgumentSpec {

    /**
     * 実行識別名の引数名。{@link Builder#runName(String)} で宣言したサブコマンドだけが受け取る。
     * 値は {@link CommandContext#runName()} で取り出し、実行中は基盤の {@code ExecutionContext.RUN_NAME} に束縛する。
     */
    public static final String RUN_NAME = "run-name";

    /** 実行識別名の型。基盤の規則にそろえ、空文字と {@code /} を含む値を拒否する。 */
    static final ArgumentType<String> RUN_NAME_TYPE = ArgumentType.of("実行識別名", s -> {
        if (s.isEmpty() || s.contains("/")) {
            throw new IllegalArgumentException("実行識別名は空でなく、/ を含まない値にしてください: " + s);
        }
        return s;
    });

    private static final ArgumentSpec NONE = new ArgumentSpec(Map.of());

    private final Map<String, Argument<?>> arguments;

    private ArgumentSpec(Map<String, Argument<?>> arguments) {
        this.arguments = arguments;
    }

    /**
     * 引数を取らない仕様を返す。
     *
     * @return 引数を取らない仕様
     */
    public static ArgumentSpec none() {
        return NONE;
    }

    /**
     * 引数の仕様を作る。{@code builder().add(...).build()} と同じ。
     *
     * @param arguments 引数の定義（使い方には、この順に出す）
     * @return 引数の仕様
     * @throws IllegalArgumentException 同じ名前の引数がある場合
     */
    public static ArgumentSpec of(Argument<?>... arguments) {
        Builder builder = builder();
        for (Argument<?> argument : arguments) {
            builder.add(argument);
        }
        return builder.build();
    }

    /**
     * 仕様を組み立てるビルダーを返す。
     *
     * <p>{@link Argument} の定数を加える（{@link Builder#add}）ほか、型名のメソッドで引数を定義できる。
     * 型名のメソッドは、省略時の値を渡さなければ必須、渡せば任意（省略時はその値）になる。
     * 直後に {@link Builder#optional()} を呼ぶと、任意（省略時は値なし）になる。
     * 型名のメソッドで定義した引数は、{@link Arguments#getString(String)} などの型名のゲッターで取り出す。
     *
     * <pre>{@code
     * ArgumentSpec.builder()
     *         .string("file", "入力ファイル")                          // 必須
     *         .string("output", "出力ファイル").optional()             // 任意・省略時は値なし
     *         .charset("encoding", StandardCharsets.UTF_8, "文字コード") // 任意・省略時は UTF-8
     *         .integer("limit", 100, "上限")
     *         .add(DATE)                                             // Argument の定数
     *         .runName("実行識別名").optional()                         // run-name=...（任意）
     *         .build();
     * }</pre>
     *
     * @return ビルダー
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 引数の定義を、定義した順に返す。
     *
     * @return 引数の定義
     */
    public List<Argument<?>> arguments() {
        return List.copyOf(arguments.values());
    }

    /**
     * 実行識別名（{@value #RUN_NAME}）を受け取るか。
     *
     * @return {@link Builder#runName(String)} で宣言していれば {@code true}
     */
    public boolean acceptsRunName() {
        return arguments.containsKey(RUN_NAME);
    }

    /**
     * 名前で引数の定義を返す。
     *
     * @param name 引数名
     * @return 引数の定義。仕様にない名前なら空
     */
    public Optional<Argument<?>> argument(String name) {
        return Optional.ofNullable(arguments.get(name));
    }

    /**
     * 引数がこの仕様の定義か。
     *
     * @param argument 引数の定義
     * @return この仕様の定義なら {@code true}
     */
    public boolean contains(Argument<?> argument) {
        return argument.equals(arguments.get(argument.name()));
    }

    /**
     * コマンドラインの引数（{@code name=value} の列）を解析する。
     *
     * @param rawArguments コマンドラインの引数（サブコマンド名より後ろ）
     * @return 解析した引数（省略時の値を補ったもの）
     * @throws ArgumentException 引数が仕様に合わない場合
     */
    public Arguments parse(List<String> rawArguments) throws ArgumentException {
        Map<String, String> raws = new LinkedHashMap<>();
        Map<String, Object> values = new LinkedHashMap<>();
        for (String raw : rawArguments) {
            int eq = raw.indexOf('=');
            if (eq <= 0) {
                throw new ArgumentException("引数は name=value の形で指定してください: " + raw);
            }
            String name = raw.substring(0, eq);
            Argument<?> argument = arguments.get(name);
            if (argument == null) {
                throw new ArgumentException("未定義の引数です: " + name);
            }
            if (raws.containsKey(name)) {
                throw new ArgumentException("引数が重複しています: " + name);
            }
            String value = raw.substring(eq + 1);
            raws.put(name, value);
            values.put(name, convert(argument, value));
        }
        List<String> missing = new ArrayList<>();
        for (Argument<?> argument : arguments.values()) {
            if (values.containsKey(argument.name())) {
                continue;
            }
            Object defaultValue = argument.defaultValue();
            if (argument.required()) {
                missing.add(argument.name());
            } else if (defaultValue != null) {
                raws.put(argument.name(), String.valueOf(defaultValue));
                values.put(argument.name(), defaultValue);
            }
        }
        if (!missing.isEmpty()) {
            throw new ArgumentException("必須の引数がありません: " + String.join(", ", missing));
        }
        return new Arguments(this, raws, values);
    }

    private static Object convert(Argument<?> argument, String value) throws ArgumentException {
        try {
            return argument.type().parse(value);
        } catch (RuntimeException e) {
            throw new ArgumentException("引数 " + argument.name() + " の値を " + argument.type().displayName()
                    + " として解釈できません: " + value, e);
        }
    }

    /** {@link ArgumentSpec} のビルダー。引数は加えた順に使い方に出す。 */
    public static final class Builder {

        private final Map<String, Argument<?>> arguments = new LinkedHashMap<>();
        private @Nullable Argument<?> last;

        private Builder() {
        }

        /**
         * 引数の定義を加える。
         *
         * @param argument 引数の定義
         * @return このビルダー
         * @throws IllegalArgumentException 同じ名前の引数が既にある場合、{@value #RUN_NAME} を
         *     {@link #runName(String)} 以外で加えた場合
         */
        public Builder add(Argument<?> argument) {
            if (argument.name().equals(RUN_NAME) && argument.type() != RUN_NAME_TYPE) {
                throw new IllegalArgumentException(RUN_NAME + " は実行識別名のために予約しています。runName(...) で宣言してください");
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
        public <T> Builder argument(String name, ArgumentType<T> type, String description) {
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
        public <T> Builder argument(String name, ArgumentType<T> type, T defaultValue, String description) {
            return add(Argument.optional(name, type, defaultValue, description));
        }

        /**
         * 実行識別名（{@code run-name=...}）を、必須の引数として受け取ると宣言する。
         * 直後に {@link #optional()} を呼ぶと任意になる（省略した場合は実行識別名を束縛しない）。
         *
         * <p>値は {@link CommandContext#runName()} で取り出す。実行中は基盤の {@code ExecutionContext.RUN_NAME} に
         * 束縛するので、{@code FileSpaceManager#currentRunSpace()} で実行領域を使える。
         * 空文字と {@code /} を含む値は、引数の誤りにする。
         *
         * @param description 説明
         * @return このビルダー
         * @throws IllegalArgumentException 既に宣言している場合
         */
        public Builder runName(String description) {
            return add(Argument.required(RUN_NAME, RUN_NAME_TYPE, description));
        }

        /**
         * 直前に加えた必須の引数を、任意（省略時は値なし）にする。
         *
         * @return このビルダー
         * @throws IllegalStateException 直前に引数を加えていない場合、直前の引数が必須でない場合
         */
        public Builder optional() {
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
            return Argument.optional(argument.name(), argument.type(), argument.description());
        }

        /**
         * 文字列の必須の引数を加える（{@link ArgumentType#STRING}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder string(String name, String description) {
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
        public Builder string(String name, String defaultValue, String description) {
            return argument(name, ArgumentType.STRING, defaultValue, description);
        }

        /**
         * 整数（int）の必須の引数を加える（{@link ArgumentType#INTEGER}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder integer(String name, String description) {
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
        public Builder integer(String name, Integer defaultValue, String description) {
            return argument(name, ArgumentType.INTEGER, defaultValue, description);
        }

        /**
         * 整数（long）の必須の引数を加える（{@link ArgumentType#LONG}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder longValue(String name, String description) {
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
        public Builder longValue(String name, Long defaultValue, String description) {
            return argument(name, ArgumentType.LONG, defaultValue, description);
        }

        /**
         * 10 進数の必須の引数を加える（{@link ArgumentType#DECIMAL}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder decimal(String name, String description) {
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
        public Builder decimal(String name, BigDecimal defaultValue, String description) {
            return argument(name, ArgumentType.DECIMAL, defaultValue, description);
        }

        /**
         * 真偽値の必須の引数を加える（{@link ArgumentType#BOOLEAN}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder bool(String name, String description) {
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
        public Builder bool(String name, Boolean defaultValue, String description) {
            return argument(name, ArgumentType.BOOLEAN, defaultValue, description);
        }

        /**
         * 日付の必須の引数を加える（{@link ArgumentType#DATE}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder date(String name, String description) {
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
        public Builder date(String name, LocalDate defaultValue, String description) {
            return argument(name, ArgumentType.DATE, defaultValue, description);
        }

        /**
         * 日時の必須の引数を加える（{@link ArgumentType#DATE_TIME}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder dateTime(String name, String description) {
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
        public Builder dateTime(String name, LocalDateTime defaultValue, String description) {
            return argument(name, ArgumentType.DATE_TIME, defaultValue, description);
        }

        /**
         * 文字コードの必須の引数を加える（{@link ArgumentType#CHARSET}）。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder charset(String name, String description) {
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
        public Builder charset(String name, Charset defaultValue, String description) {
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
        public <E extends Enum<E>> Builder enumeration(String name, Class<E> enumType, String description) {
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
        public <E extends Enum<E>> Builder enumeration(
                String name, Class<E> enumType, E defaultValue, String description) {
            return argument(name, ArgumentType.enumOf(enumType), defaultValue, description);
        }

        /**
         * 仕様を作る。ビルダーはその後も使えるが、作った仕様には影響しない。
         *
         * @return 引数の仕様
         */
        public ArgumentSpec build() {
            return arguments.isEmpty() ? NONE
                    : new ArgumentSpec(Collections.unmodifiableMap(new LinkedHashMap<>(arguments)));
        }
    }
}
