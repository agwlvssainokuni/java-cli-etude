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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** コマンドラインの引数を、{@link ArgumentSpec} に従って解析する（規則は {@link ArgumentSpec} を参照）。 */
final class ArgumentParser {

    private ArgumentParser() {
    }

    /**
     * コマンドラインの引数を解析する。
     *
     * @param spec 引数の仕様
     * @param rawArguments コマンドラインの引数（サブコマンド名より後ろ）
     * @return 解析した引数（省略時の値を補ったもの）
     * @throws ArgumentException 引数が仕様に合わない場合
     */
    static Arguments parse(ArgumentSpec spec, List<String> rawArguments) throws ArgumentException {
        Map<String, String> raws = new LinkedHashMap<>();
        Map<String, Object> values = new LinkedHashMap<>();
        for (String raw : rawArguments) {
            int eq = raw.indexOf('=');
            if (eq <= 0) {
                throw new ArgumentException("引数は name=value の形で指定してください: " + raw);
            }
            String name = raw.substring(0, eq);
            Argument<?> argument = spec.argument(name).orElse(null);
            if (argument == null) {
                throw new ArgumentException("未定義の引数です: " + name);
            }
            if (raws.containsKey(name)) {
                throw new ArgumentException("引数が重複しています: " + name);
            }
            String value = raw.substring(eq + 1);
            raws.put(name, argument.displayedValue(value));
            values.put(name, convert(argument, value));
        }
        List<String> missing = new ArrayList<>();
        for (Argument<?> argument : spec.arguments()) {
            if (values.containsKey(argument.name())) {
                continue;
            }
            Object defaultValue = argument.defaultValue();
            if (argument.required()) {
                missing.add(argument.name());
            } else if (defaultValue != null) {
                raws.put(argument.name(), argument.displayedDefaultValue().orElseThrow());
                values.put(argument.name(), defaultValue);
            }
        }
        if (!missing.isEmpty()) {
            throw new ArgumentException("必須の引数がありません: " + String.join(", ", missing));
        }
        return new Arguments(spec, raws, values);
    }

    /**
     * 値を引数の型に変換する。変換の関数が投げた例外は、変換できない値（利用者の誤り）として {@link ArgumentException} にする。
     * 変換の関数が {@code null} を返した場合は、プログラムの誤りとして {@link IllegalStateException} を投げる
     * （利用者の誤りにはしない）。
     */
    private static Object convert(Argument<?> argument, String value) throws ArgumentException {
        Object converted;
        try {
            converted = argument.type().apply(value);
        } catch (ArgumentType.NullResultException e) {
            // リストの要素の変換の関数が null を返した（プログラムの誤り）
            throw new IllegalStateException("引数 " + argument.name() + " の値を変換できません", e);
        } catch (RuntimeException e) {
            String shown = argument.sensitive() ? "（秘密の値のため表示しない）" : ": " + value;
            throw new ArgumentException("引数 " + argument.name() + " の値を " + argument.type().displayName()
                    + " として解釈できません" + shown, e);
        }
        if (converted == null) {
            throw new IllegalStateException("引数 " + argument.name() + " の値を変換できません", argument.type().nullResult());
        }
        checkConstraints(argument, converted, value);
        return converted;
    }

    /** 変換した値が、引数の制約に合うかを調べる。合わなければ、最初の制約を引数の誤りとして報告する。 */
    private static <T> void checkConstraints(Argument<T> argument, Object converted, String value)
            throws ArgumentException {
        @SuppressWarnings("unchecked") // converted は argument の型で変換した値
        T typed = (T) converted;
        for (ArgumentConstraint<? super T> constraint : argument.constraints()) {
            if (!constraint.accepts(typed)) {
                String shown = argument.sensitive() ? "（秘密の値のため表示しない）" : ": " + value;
                throw new ArgumentException(
                        "引数 " + argument.name() + " の値が条件（" + constraint.description() + "）に合いません" + shown);
            }
        }
    }
}
