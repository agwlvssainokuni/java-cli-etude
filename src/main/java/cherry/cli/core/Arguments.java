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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** {@link ArgumentSpec} にしたがって解析した引数。省略時の値は補ってある。 */
public final class Arguments {

    private final ArgumentSpec spec;
    private final Map<String, String> values;

    Arguments(ArgumentSpec spec, Map<String, String> values) {
        this.spec = spec;
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    /**
     * 引数の値を返す。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合（プログラムの誤り）
     */
    public Optional<String> find(String name) {
        if (spec.definition(name).isEmpty()) {
            throw new IllegalArgumentException("引数の仕様にない名前です: " + name);
        }
        return Optional.ofNullable(values.get(name));
    }

    /**
     * 値がある引数の値を返す（必須の引数、省略時の値がある引数に使う）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public String get(String name) {
        return find(name).orElseThrow(() -> new IllegalStateException("引数に値がありません: " + name));
    }

    /**
     * 値がある引数を、名前と値の対応で返す。
     *
     * @return 名前と値の対応（変更不可）
     */
    public Map<String, String> asMap() {
        return values;
    }
}
