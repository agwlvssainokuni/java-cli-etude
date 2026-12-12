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
import java.util.Optional;

/**
 * サブコマンドが受け取る引数の仕様。
 *
 * <p>コマンドラインでは、引数を {@code name=value} の形で指定する。値は最初の {@code =} より後ろのすべて
 * （空文字や {@code =} を含んでよい）。次の場合は {@link ArgumentException} にする。
 * <ul>
 *   <li>{@code =} を含まない、または名前が空
 *   <li>仕様にない名前
 *   <li>同じ名前を 2 回以上指定した
 *   <li>必須の引数がない
 * </ul>
 *
 * <pre>{@code
 * ArgumentSpec.builder()
 *         .required("file", "入力ファイル")
 *         .optional("output", "結果の出力先")
 *         .optional("encoding", "UTF-8", "文字コード")
 *         .build();
 * }</pre>
 */
public final class ArgumentSpec {

    private static final ArgumentSpec NONE = new ArgumentSpec(Map.of());

    private final Map<String, ArgumentDefinition> definitions;

    private ArgumentSpec(Map<String, ArgumentDefinition> definitions) {
        this.definitions = definitions;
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
     * 仕様を組み立てるビルダーを返す。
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
    public List<ArgumentDefinition> definitions() {
        return List.copyOf(definitions.values());
    }

    /**
     * 引数の定義を返す。
     *
     * @param name 引数名
     * @return 引数の定義。仕様にない名前なら空
     */
    public Optional<ArgumentDefinition> definition(String name) {
        return Optional.ofNullable(definitions.get(name));
    }

    /**
     * コマンドラインの引数（{@code name=value} の列）を解析する。
     *
     * @param rawArguments コマンドラインの引数（サブコマンド名より後ろ）
     * @return 解析した引数（省略時の値を補ったもの）
     * @throws ArgumentException 引数が仕様に合わない場合
     */
    public Arguments parse(List<String> rawArguments) throws ArgumentException {
        Map<String, String> values = new LinkedHashMap<>();
        for (String raw : rawArguments) {
            int eq = raw.indexOf('=');
            if (eq <= 0) {
                throw new ArgumentException("引数は name=value の形で指定してください: " + raw);
            }
            String name = raw.substring(0, eq);
            if (!definitions.containsKey(name)) {
                throw new ArgumentException("未定義の引数です: " + name);
            }
            if (values.putIfAbsent(name, raw.substring(eq + 1)) != null) {
                throw new ArgumentException("引数が重複しています: " + name);
            }
        }
        List<String> missing = new ArrayList<>();
        for (ArgumentDefinition definition : definitions.values()) {
            if (values.containsKey(definition.name())) {
                continue;
            }
            if (definition.required()) {
                missing.add(definition.name());
            } else if (definition.defaultValue() != null) {
                values.put(definition.name(), definition.defaultValue());
            }
        }
        if (!missing.isEmpty()) {
            throw new ArgumentException("必須の引数がありません: " + String.join(", ", missing));
        }
        return new Arguments(this, values);
    }

    /** {@link ArgumentSpec} のビルダー。 */
    public static final class Builder {

        private final Map<String, ArgumentDefinition> definitions = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * 必須の引数を加える。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder required(String name, String description) {
            return add(new ArgumentDefinition(name, true, null, description));
        }

        /**
         * 任意の引数（省略時は値なし）を加える。
         *
         * @param name 引数名
         * @param description 説明
         * @return このビルダー
         */
        public Builder optional(String name, String description) {
            return add(new ArgumentDefinition(name, false, null, description));
        }

        /**
         * 任意の引数（省略時は {@code defaultValue}）を加える。
         *
         * @param name 引数名
         * @param defaultValue 省略時の値
         * @param description 説明
         * @return このビルダー
         */
        public Builder optional(String name, String defaultValue, String description) {
            return add(new ArgumentDefinition(name, false, defaultValue, description));
        }

        /**
         * 定義を加える。
         *
         * @param definition 引数の定義
         * @return このビルダー
         * @throws IllegalArgumentException 同じ名前の引数が既にある場合
         */
        public Builder add(ArgumentDefinition definition) {
            if (definitions.putIfAbsent(definition.name(), definition) != null) {
                throw new IllegalArgumentException("引数名が重複しています: " + definition.name());
            }
            return this;
        }

        /**
         * 仕様を作る。
         *
         * @return 引数の仕様
         */
        public ArgumentSpec build() {
            return new ArgumentSpec(Collections.unmodifiableMap(new LinkedHashMap<>(definitions)));
        }
    }
}
