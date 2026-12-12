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

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * 引数 1 つ分の定義。サブコマンドの定数として宣言し、{@link ArgumentSpecBuilder#add} で仕様にまとめ、
 * 解析した値を {@link Arguments#get(Argument)} で型付きで取り出す鍵として使う。
 *
 * <pre>{@code
 * static final Argument<String> FILE = Argument.required("file", ArgumentType.STRING, "入力ファイル");
 * static final Argument<Integer> LIMIT = Argument.optional("limit", ArgumentType.INTEGER, 100, "上限");
 * static final Argument<LocalDate> DATE = Argument.optional("date", ArgumentType.DATE, "基準日");
 * }</pre>
 *
 * @param <T> 値の型
 * @param name 引数名（英字で始まり、英数字・{@code .}・{@code _}・{@code -} からなる）
 * @param type 値の型
 * @param required 必須か
 * @param defaultValue 省略時の値（必須の引数では {@code null}。任意の引数で {@code null} なら、省略時は値なし）
 * @param description 使い方の表示に出す説明
 */
public record Argument<T>(
        String name, ArgumentType<T> type, boolean required, @Nullable T defaultValue, String description) {

    private static final Pattern NAME = Pattern.compile("[A-Za-z][A-Za-z0-9._-]*");

    /**
     * 定義を検査する。
     *
     * @param name 引数名
     * @param type 値の型
     * @param required 必須か
     * @param defaultValue 省略時の値
     * @param description 説明
     * @throws IllegalArgumentException 引数名が規則に合わない場合、必須の引数に省略時の値を指定した場合
     */
    public Argument {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("引数名が規則に合いません: " + name);
        }
        if (required && defaultValue != null) {
            throw new IllegalArgumentException("必須の引数に省略時の値は指定できません: " + name);
        }
    }

    /**
     * 省略時の値を、コマンドラインでの書き方（{@link ArgumentType#format}）で返す。
     *
     * @return 省略時の値の文字列。省略時の値がなければ空
     */
    public Optional<String> formattedDefaultValue() {
        return Optional.ofNullable(defaultValue).map(type::format);
    }

    /**
     * 必須の引数を定義する。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型
     * @param description 説明
     * @return 定義
     */
    public static <T> Argument<T> required(String name, ArgumentType<T> type, String description) {
        return new Argument<>(name, type, true, null, description);
    }

    /**
     * 任意の引数（省略時は値なし）を定義する。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型
     * @param description 説明
     * @return 定義
     */
    public static <T> Argument<T> optional(String name, ArgumentType<T> type, String description) {
        return new Argument<>(name, type, false, null, description);
    }

    /**
     * 任意の引数（省略時は {@code defaultValue}）を定義する。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型
     * @param defaultValue 省略時の値
     * @param description 説明
     * @return 定義
     */
    public static <T> Argument<T> optional(String name, ArgumentType<T> type, T defaultValue, String description) {
        return new Argument<>(name, type, false, Objects.requireNonNull(defaultValue, "defaultValue"), description);
    }
}
