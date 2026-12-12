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

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;

/** 値の制約：{@code min}・{@code max}・{@code matches}・{@code minSize}・{@code maxSize}・{@code withConstraint}。 */
class ArgumentConstraintTest {

    @Test
    void constrainsNumbersWithMinAndMax() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .integer("times", 1, "回数").min(1).max(10)
                .longValue("size", "サイズ").optional().min(0)
                .decimal("rate", new BigDecimal("0.5"), "率").max(1)
                .build();
        assertThat(spec.parse(List.of("times=10", "size=0", "rate=1")).getInteger("times")).isEqualTo(10);
        assertThatThrownBy(() -> spec.parse(List.of("times=0")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 times の値が条件（1 以上）に合いません: 0");
        assertThatThrownBy(() -> spec.parse(List.of("times=11")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 times の値が条件（10 以下）に合いません: 11");
        assertThatThrownBy(() -> spec.parse(List.of("size=-1")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 size の値が条件（0 以上）に合いません: -1");
        assertThatThrownBy(() -> spec.parse(List.of("rate=1.5")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 rate の値が条件（1 以下）に合いません: 1.5");
    }

    @Test
    void constrainsStringWithPattern() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().string("code", "コード").matches("[A-Z]{3}").build();
        assertThat(spec.parse(List.of("code=ABC")).getString("code")).isEqualTo("ABC");
        // 値の全体が一致しなければならない
        assertThatThrownBy(() -> spec.parse(List.of("code=ABCD")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 code の値が条件（形 [A-Z]{3}）に合いません: ABCD");
    }

    @Test
    void constrainsWithCustomPredicate() throws ArgumentException {
        Argument<Integer> port = Argument.required("port", ArgumentType.INTEGER, "ポート")
                .withConstraint("1〜65535", p -> 1 <= p && p <= 65535);
        ArgumentSpec spec = ArgumentSpec.builder().add(port).build();
        assertThat(spec.parse(List.of("port=8080")).get(port)).isEqualTo(8080);
        assertThatThrownBy(() -> spec.parse(List.of("port=0")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 port の値が条件（1〜65535）に合いません: 0");
    }

    @Test
    void rejectsDefaultValueViolatingConstraint() {
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("times", 0, "回数").min(1))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数 times の省略時の値が条件（1 以上）に合いません");
        assertThatThrownBy(() -> Argument.optional("n", ArgumentType.INTEGER, 0, "").withConstraint("正の数", n -> n > 0))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数 n の省略時の値が条件（正の数）に合いません");
    }

    @Test
    void rejectsMisplacedConstraints() {
        assertThatThrownBy(() -> ArgumentSpec.builder().min(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("min() の前に引数を加えてください");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "").max(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("max() は整数・10 進数の引数だけに付けられます: s");
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("i", "").matches("[0-9]+"))
                .isInstanceOf(IllegalStateException.class).hasMessage("matches() は文字列の引数だけに付けられます: i");
    }

    @Test
    void keepsConstraintsWithOptionalAndSensitive() {
        ArgumentSpec spec = ArgumentSpec.builder().integer("pin", "暗証番号").min(1000).optional().sensitive().build();
        Argument<?> pin = spec.argument("pin").orElseThrow();
        assertThat(pin.constraints()).extracting(ArgumentConstraint::description).containsExactly("1000 以上");
        assertThat(pin.required()).isFalse();
        // 秘密の値は、制約の誤りのメッセージにも出さない
        assertThatThrownBy(() -> spec.parse(List.of("pin=12")))
                .isInstanceOf(ArgumentException.class)
                .hasMessage("引数 pin の値が条件（1000 以上）に合いません（秘密の値のため表示しない）");
    }

    @Test
    void constrainsListSize() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("files", ArgumentType.STRING, "ファイル").minSize(1).maxSize(2).build();
        assertThat(spec.parse(List.of("files=a,b")).getList("files", ArgumentType.STRING)).hasSize(2);
        assertThatThrownBy(() -> spec.parse(List.of("files=")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 files の値が条件（要素 1 個以上）に合いません: ");
        assertThatThrownBy(() -> spec.parse(List.of("files=a,b,c")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 files の値が条件（要素 2 個以下）に合いません: a,b,c");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "").minSize(1))
                .isInstanceOf(IllegalStateException.class).hasMessage("minSize() はリストの引数だけに付けられます: s");
    }

    @Test
    void matchesRejectsInvalidRegexFirst() {
        // 正規表現を最初にコンパイルするので、直前の引数がない・型が違うより先に PatternSyntaxException
        assertThatThrownBy(() -> ArgumentSpec.builder().matches("["))
                .isInstanceOf(PatternSyntaxException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("i", "").matches("["))
                .isInstanceOf(PatternSyntaxException.class);
    }
}
