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

import java.util.List;
import org.junit.jupiter.api.Test;

/** 予約した引数（{@code run-name}・{@code dry-run}）：宣言・受け取り・予約。 */
class ReservedArgumentTest {

    @Test
    void acceptsRunName() throws ArgumentException {
        ArgumentSpec required = ArgumentSpec.builder().string("file", "入力").runName("実行識別名").build();
        assertThat(required.acceptsRunName()).isTrue();
        assertThat(required.parse(List.of("file=a", "run-name=run-1")).runName()).hasValue("run-1");
        assertThatThrownBy(() -> required.parse(List.of("file=a"))).hasMessageContaining("必須の引数がありません: run-name");
        assertThatThrownBy(() -> required.parse(List.of("file=a", "run-name=a/b")))
                .hasMessageContaining("実行識別名 として解釈できません");
        assertThatThrownBy(() -> required.parse(List.of("file=a", "run-name="))).isInstanceOf(ArgumentException.class);

        ArgumentSpec optional = ArgumentSpec.builder().runName("実行識別名").optional().build();
        assertThat(optional.parse(List.of()).runName()).isEmpty();

        ArgumentSpec none = ArgumentSpec.builder().string("file", "入力").build();
        assertThat(none.acceptsRunName()).isFalse();
        assertThat(none.parse(List.of("file=a")).runName()).isEmpty();
        assertThatThrownBy(() -> none.parse(List.of("file=a", "run-name=run-1")))
                .hasMessageContaining("未定義の引数です: run-name");
    }

    @Test
    void reservesRunName() {
        assertThatThrownBy(() -> ArgumentSpec.builder().string("run-name", "x"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("予約");
        assertThatThrownBy(() -> ArgumentSpec.builder().runName("a").runName("b"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("重複");
    }

    @Test
    void acceptsDryRun() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().string("file", "入力").dryRun("試しに動かす").build();
        assertThat(spec.parse(List.of("file=a")).dryRun()).isFalse();
        assertThat(spec.parse(List.of("file=a")).asMap()).containsEntry("dry-run", "false");
        assertThat(spec.parse(List.of("file=a", "dry-run=true")).dryRun()).isTrue();
        assertThat(spec.parse(List.of("file=a", "dry-run=FALSE")).dryRun()).isFalse();
        assertThatThrownBy(() -> spec.parse(List.of("file=a", "dry-run=yes")))
                .isInstanceOf(ArgumentException.class).hasMessage("引数 dry-run の値を true|false として解釈できません: yes");

        ArgumentSpec none = ArgumentSpec.builder().string("file", "入力").build();
        assertThat(none.parse(List.of("file=a")).dryRun()).isFalse();
        assertThatThrownBy(() -> none.parse(List.of("file=a", "dry-run=true")))
                .isInstanceOf(ArgumentException.class).hasMessage("未定義の引数です: dry-run");
    }

    @Test
    void reservesDryRun() {
        assertThatThrownBy(() -> ArgumentSpec.builder().bool("dry-run", "x"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("予約").hasMessageContaining("dryRun(...)");
        assertThatThrownBy(() -> ArgumentSpec.builder().dryRun("a").dryRun("b"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("引数名が重複しています: dry-run");
    }
}
