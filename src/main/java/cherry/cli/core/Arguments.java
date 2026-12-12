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
    private final Map<String, String> raws;
    private final Map<String, Object> values;

    Arguments(ArgumentSpec spec, Map<String, String> raws, Map<String, Object> values) {
        this.spec = spec;
        this.raws = Collections.unmodifiableMap(new LinkedHashMap<>(raws));
        this.values = Map.copyOf(values);
    }

    /**
     * 引数の値を返す。
     *
     * @param <T> 値の型
     * @param argument 引数の定義
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない定義の場合（プログラムの誤り）
     */
    public <T> Optional<T> find(Argument<T> argument) {
        if (!spec.contains(argument)) {
            throw new IllegalArgumentException("引数の仕様にない定義です: " + argument.name());
        }
        @SuppressWarnings("unchecked") // parse で argument.type() により変換した値なので、型は T
        T value = (T) values.get(argument.name());
        return Optional.ofNullable(value);
    }

    /**
     * 値がある引数の値を返す（必須の引数、省略時の値がある引数に使う）。
     *
     * @param <T> 値の型
     * @param argument 引数の定義
     * @return 値
     * @throws IllegalArgumentException 仕様にない定義の場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public <T> T get(Argument<T> argument) {
        return find(argument).orElseThrow(() -> new IllegalStateException("引数に値がありません: " + argument.name()));
    }

    /**
     * 値がある引数を、名前と文字列の値の対応で返す（記録用。省略時の値は文字列にしたもの）。
     *
     * @return 名前と文字列の値の対応（変更不可）
     */
    public Map<String, String> asMap() {
        return raws;
    }
}
