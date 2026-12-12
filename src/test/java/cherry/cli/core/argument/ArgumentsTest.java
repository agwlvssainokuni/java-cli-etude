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

import static cherry.cli.core.argument.TestArguments.OUTPUT;
import static cherry.cli.core.argument.TestArguments.standardSpec;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.cli.core.argument.TestArguments.Mode;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 解析した値の取り出し（{@link Arguments}）：定義・名前と型による取り出しと、その誤り。 */
class ArgumentsTest {

    private final ArgumentSpec spec = standardSpec();

    @Test
    void rejectsUndeclaredLookup() throws ArgumentException {
        Arguments args = spec.parse(List.of("file=a"));
        Argument<String> other = Argument.optional("other", ArgumentType.STRING, "");
        Argument<Integer> sameNameOtherType = Argument.required("file", ArgumentType.INTEGER, "入力");
        assertThatThrownBy(() -> args.find(other)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.find(sameNameOtherType)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.get(OUTPUT)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsTypeMismatchAndUnknownNameInGetters() throws ArgumentException {
        Arguments args = ArgumentSpec.builder().string("file", "入力").integer("limit", 1, "上限").build()
                .parse(List.of("file=a"));
        assertThatThrownBy(() -> args.getInteger("file")).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("引数 file の型は 文字列 です");
        assertThatThrownBy(() -> args.getString("nothing")).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("仕様にない名前");
        assertThatThrownBy(() -> args.getEnum("limit", Mode.class)).isInstanceOf(IllegalArgumentException.class);
        assertThat(ArgumentType.enumOf(Mode.class)).isSameAs(ArgumentType.enumOf(Mode.class));
    }

    @Test
    void typeNamedGetterWithoutValueFails() throws ArgumentException {
        Arguments args = ArgumentSpec.builder().string("output", "出力").optional().build().parse(List.of());
        assertThatThrownBy(() -> args.getString("output"))
                .isInstanceOf(IllegalStateException.class).hasMessage("引数に値がありません: output");
    }
}
