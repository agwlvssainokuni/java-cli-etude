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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class ArgumentSpecTest {

    private final ArgumentSpec spec = ArgumentSpec.builder()
            .required("file", "入力")
            .optional("output", "出力")
            .optional("encoding", "UTF-8", "文字コード")
            .build();

    @Test
    void parsesAndFillsDefaults() throws ArgumentException {
        Arguments args = spec.parse(List.of("file=a=b.txt"));
        assertThat(args.get("file")).isEqualTo("a=b.txt");
        assertThat(args.find("output")).isEmpty();
        assertThat(args.get("encoding")).isEqualTo("UTF-8");
        assertThat(args.asMap()).containsOnlyKeys("file", "encoding");
    }

    @Test
    void acceptsEmptyValue() throws ArgumentException {
        assertThat(spec.parse(List.of("file=", "output=")).get("output")).isEmpty();
    }

    @Test
    void rejectsMalformed() {
        assertThatThrownBy(() -> spec.parse(List.of("file"))).isInstanceOf(ArgumentException.class)
                .hasMessageContaining("name=value");
        assertThatThrownBy(() -> spec.parse(List.of("=x"))).isInstanceOf(ArgumentException.class);
    }

    @Test
    void rejectsUnknownDuplicateAndMissing() {
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "foo=1"))).hasMessageContaining("未定義の引数です: foo");
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "file=b"))).hasMessageContaining("重複");
        assertThatThrownBy(() -> spec.parse(List.of())).hasMessageContaining("必須の引数がありません: file");
    }

    @Test
    void rejectsUndeclaredLookup() throws ArgumentException {
        Arguments args = spec.parse(List.of("file=a"));
        assertThatThrownBy(() -> args.find("foo")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.get("output")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsBadDefinitions() {
        assertThatThrownBy(() -> ArgumentSpec.builder().required("a", "").required("a", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ArgumentDefinition("a", true, "x", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ArgumentDefinition("--a", false, null, ""))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
