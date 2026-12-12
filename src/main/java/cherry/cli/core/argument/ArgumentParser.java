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
            raws.put(name, value);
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
                raws.put(argument.name(), argument.formattedDefaultValue().orElseThrow());
                values.put(argument.name(), defaultValue);
            }
        }
        if (!missing.isEmpty()) {
            throw new ArgumentException("必須の引数がありません: " + String.join(", ", missing));
        }
        return new Arguments(spec, raws, values);
    }

    private static Object convert(Argument<?> argument, String value) throws ArgumentException {
        try {
            return argument.type().parse(value);
        } catch (RuntimeException e) {
            throw new ArgumentException("引数 " + argument.name() + " の値を " + argument.type().displayName()
                    + " として解釈できません: " + value, e);
        }
    }
}
