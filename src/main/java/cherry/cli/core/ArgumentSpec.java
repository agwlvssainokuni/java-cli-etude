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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
 */
public final class ArgumentSpec {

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
     * <pre>{@code
     * ArgumentSpec.builder()
     *         .add(FILE)
     *         .add(OUTPUT)
     *         .add(ENCODING)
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

        private Builder() {
        }

        /**
         * 引数の定義を加える。
         *
         * @param argument 引数の定義
         * @return このビルダー
         * @throws IllegalArgumentException 同じ名前の引数が既にある場合
         */
        public Builder add(Argument<?> argument) {
            if (arguments.putIfAbsent(argument.name(), argument) != null) {
                throw new IllegalArgumentException("引数名が重複しています: " + argument.name());
            }
            return this;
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
