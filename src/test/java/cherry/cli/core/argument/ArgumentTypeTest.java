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

import cherry.cli.core.argument.TestArguments.Mode;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 値の型（{@link ArgumentType}）：独自の型、値の書き方、リストの型、変換の関数が {@code null} を返す誤り。 */
class ArgumentTypeTest {

    @Test
    void customTypeWithBuilder() throws ArgumentException {
        ArgumentType<Integer> percent = ArgumentType.of("百分率", Integer::valueOf);
        Arguments args = ArgumentSpec.builder().argument("p", percent, 50, "百分率").build().parse(List.of());
        assertThat(args.get("p", percent)).isEqualTo(50);
        assertThatThrownBy(() -> args.get("p", ArgumentType.INTEGER)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void customTypeFormatsDefaultValue() throws ArgumentException {
        ArgumentType<Integer> plain = ArgumentType.of("百分率", Integer::valueOf);
        ArgumentType<Integer> percent = ArgumentType.of("百分率", s -> Integer.valueOf(s.replace("%", "")), p -> p + "%");
        ArgumentSpec spec = ArgumentSpec.builder().argument("a", plain, 50, "").argument("b", percent, 50, "")
                .argument("c", percent, "").optional().build();
        assertThat(spec.parse(List.of()).asMap()).containsEntry("a", "50").containsEntry("b", "50%")
                .doesNotContainKey("c");
        assertThat(spec.parse(List.of("b=50%")).get("b", percent)).isEqualTo(50);
        assertThat(spec.argument("c").orElseThrow().formattedDefaultValue()).isEmpty();
    }

    @Test
    void customType() throws ArgumentException {
        Argument<Integer> port = Argument.required("port", ArgumentType.of("ポート番号", s -> {
            int value = Integer.parseInt(s);
            if (value < 1 || value > 65535) {
                throw new IllegalArgumentException("範囲外");
            }
            return value;
        }), "ポート");
        ArgumentSpec custom = ArgumentSpec.builder().add(port).build();
        assertThat(custom.parse(List.of("port=8080")).get(port)).isEqualTo(8080);
        assertThatThrownBy(() -> custom.parse(List.of("port=0"))).hasMessageContaining("ポート番号");
    }

    @Test
    void converterReturningNullIsProgrammingError() {
        ArgumentType<String> broken = ArgumentType.of("壊れた型", _ -> null);
        ArgumentSpec spec = ArgumentSpec.builder().argument("v", broken, "値").build();
        // 利用者の誤り（ArgumentException）ではなく、プログラムの誤り（IllegalStateException）にする
        assertThatThrownBy(() -> spec.parse(List.of("v=x")))
                .isInstanceOf(IllegalStateException.class).hasMessage("引数 v の値を変換できません")
                .cause().hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
        assertThatThrownBy(() -> broken.parse("x"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
    }

    @Test
    void parsesCommaSeparatedList() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("files", ArgumentType.STRING, "ファイル").build();
        Arguments args = spec.parse(List.of("files=a.txt,b.txt"));
        assertThat(args.getList("files", ArgumentType.STRING)).containsExactly("a.txt", "b.txt");
        assertThat(args.asMap()).containsEntry("files", "a.txt,b.txt");
        // 空の値は空のリスト、空の要素は空文字
        assertThat(spec.parse(List.of("files=")).getList("files", ArgumentType.STRING)).isEmpty();
        assertThat(spec.parse(List.of("files=a,,b")).getList("files", ArgumentType.STRING)).containsExactly("a", "", "b");
        assertThatThrownBy(() -> args.getList("files", ArgumentType.STRING).add("c"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void convertsEachListElement() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().list("ids", ArgumentType.INTEGER, "番号").build();
        assertThat(spec.parse(List.of("ids=1,2,3")).getList("ids", ArgumentType.INTEGER)).containsExactly(1, 2, 3);
        assertThatThrownBy(() -> spec.parse(List.of("ids=1,x")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 ids の値を 整数,... として解釈できません: 1,x");
        // 定義と違う要素の型では取り出せない
        assertThatThrownBy(() -> spec.parse(List.of("ids=1")).getList("ids", ArgumentType.STRING))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void formatsListDefaultValue() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder()
                .list("modes", ArgumentType.enumOf(Mode.class), List.of(Mode.FULL, Mode.DRY_RUN), "モード")
                .list("tags", ArgumentType.STRING, "タグ").optional()
                .build();
        Arguments args = spec.parse(List.of());
        assertThat(args.getList("modes", ArgumentType.enumOf(Mode.class))).containsExactly(Mode.FULL, Mode.DRY_RUN);
        assertThat(args.asMap()).containsEntry("modes", "full,dry-run").doesNotContainKey("tags");
        assertThat(args.findList("tags", ArgumentType.STRING)).isEmpty();
    }

    @Test
    void sharesListTypePerElementType() throws ArgumentException {
        assertThat(ArgumentType.listOf(ArgumentType.STRING)).isSameAs(ArgumentType.listOf(ArgumentType.STRING));
        assertThat(ArgumentType.listOf(ArgumentType.STRING).displayName()).isEqualTo("文字列,...");
        assertThatThrownBy(() -> ArgumentType.listOf(ArgumentType.listOf(ArgumentType.STRING)))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("リストの型を要素にはできません: 文字列,...");
        // 定数で定義して、定数で取り出せる
        Argument<List<String>> files = Argument.required("files", ArgumentType.listOf(ArgumentType.STRING), "ファイル");
        assertThat(ArgumentSpec.builder().add(files).build().parse(List.of("files=x,y")).get(files)).containsExactly("x", "y");
    }

    @Test
    void listElementConverterReturningNullIsProgrammingError() {
        ArgumentType<String> broken = ArgumentType.of("壊れた型", _ -> null);
        ArgumentSpec spec = ArgumentSpec.builder().list("v", broken, "値").build();
        assertThatThrownBy(() -> spec.parse(List.of("v=x")))
                .isInstanceOf(IllegalStateException.class).isNotInstanceOf(ArgumentException.class)
                .hasMessage("引数 v の値を変換できません")
                .cause().hasMessage("型 壊れた型 の変換の関数が null を返しました（null を返してはならない）");
    }

    @Test
    void parseReturnsConvertedValue() {
        assertThat(ArgumentType.INTEGER.parse("12")).isEqualTo(12);
        assertThat(ArgumentType.enumOf(TestArguments.Mode.class).parse("dry-run")).isEqualTo(TestArguments.Mode.DRY_RUN);
        assertThat(ArgumentType.listOf(ArgumentType.STRING).parse("a,b")).containsExactly("a", "b");
    }
}
