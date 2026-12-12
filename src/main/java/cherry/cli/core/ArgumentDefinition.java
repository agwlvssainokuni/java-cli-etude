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

import java.util.Objects;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * 引数 1 つ分の定義。
 *
 * @param name 引数名（英字で始まり、英数字・{@code .}・{@code _}・{@code -} からなる）
 * @param required 必須か
 * @param defaultValue 省略時の値（必須の引数では {@code null}。任意の引数で {@code null} なら、省略時は値なし）
 * @param description 使い方の表示に出す説明
 */
public record ArgumentDefinition(String name, boolean required, @Nullable String defaultValue, String description) {

    private static final Pattern NAME = Pattern.compile("[A-Za-z][A-Za-z0-9._-]*");

    /**
     * 定義を検査する。
     *
     * @param name 引数名
     * @param required 必須か
     * @param defaultValue 省略時の値
     * @param description 説明
     * @throws IllegalArgumentException 引数名が規則に合わない場合、必須の引数に省略時の値を指定した場合
     */
    public ArgumentDefinition {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("引数名が規則に合いません: " + name);
        }
        if (required && defaultValue != null) {
            throw new IllegalArgumentException("必須の引数に省略時の値は指定できません: " + name);
        }
    }
}
