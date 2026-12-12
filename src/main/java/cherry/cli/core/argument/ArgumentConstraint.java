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
import java.util.function.Predicate;

/**
 * 引数の値の制約（範囲・形など）。解析で、型に変換したあとの値を検査する。
 *
 * <p>制約に合わない値は、引数の誤り（{@link ArgumentException}）になる。説明は、使い方と誤りのメッセージに出す。
 * 組み込みの制約は {@link ArgumentSpecBuilder#min(long)}・{@link ArgumentSpecBuilder#max(long)}・
 * {@link ArgumentSpecBuilder#matches(String)} で付け、独自の制約は {@link Argument#withConstraint} で付ける。
 *
 * @param <T> 値の型
 * @param description 制約の説明（例：{@code 1 以上}）
 * @param test 値が制約に合うか
 */
public record ArgumentConstraint<T>(String description, Predicate<? super T> test) {

    /**
     * 制約を作る。
     *
     * @param description 制約の説明
     * @param test 値が制約に合うか
     */
    public ArgumentConstraint {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(test, "test");
    }

    /**
     * 値が制約に合うか。
     *
     * @param value 値
     * @return 合えば {@code true}
     */
    public boolean accepts(T value) {
        return test.test(value);
    }
}
