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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.util.List;
import org.junit.jupiter.api.Test;

/** 秘密の値（{@code sensitive()}）：記録と誤りのメッセージに値を出さないこと。 */
class SensitiveArgumentTest {

    @Test
    void masksSensitiveValuesInAsMap() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .string("user", "利用者")
                .string("token", "トークン").sensitive()
                .string("pin", "0000", "暗証番号").sensitive()
                .build();
        Arguments args = spec.parse(List.of("user=u", "token=t0k3n"));
        assertThat(args.asMap()).containsExactly(entry("user", "u"), entry("token", "***"), entry("pin", "***"));
        // 取り出す値は、指定した値・省略時の値のまま
        assertThat(args.getString("token")).isEqualTo("t0k3n");
        assertThat(args.getString("pin")).isEqualTo("0000");
    }

    @Test
    void hidesSensitiveValueInParseError() {
        ArgumentSpec spec = ArgumentSpec.builder().integer("pin", "暗証番号").sensitive().build();
        assertThatThrownBy(() -> spec.parse(List.of("pin=secret-1")))
                .isInstanceOf(ArgumentException.class)
                .hasMessage("引数 pin の値を 整数 として解釈できません（秘密の値のため表示しない）");
    }

    @Test
    void combinesSensitiveWithOptionalInEitherOrder() {
        ArgumentSpec spec = ArgumentSpec.builder()
                .string("a", "").sensitive().optional()
                .string("b", "").optional().sensitive()
                .build();
        for (String name : List.of("a", "b")) {
            Argument<?> argument = spec.argument(name).orElseThrow();
            assertThat(argument.sensitive()).as(name).isTrue();
            assertThat(argument.required()).as(name).isFalse();
        }
    }

    @Test
    void rejectsSensitiveBeforeAnyArgument() {
        assertThatThrownBy(() -> ArgumentSpec.builder().sensitive())
                .isInstanceOf(IllegalStateException.class).hasMessage("sensitive() の前に引数を加えてください");
    }
}
