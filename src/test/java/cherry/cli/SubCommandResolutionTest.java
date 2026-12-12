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

package cherry.cli;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.cli.core.testing.CliResult;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;

/** サブコマンドの解決と使い方：サブコマンドがない・不明、組み込みの {@code help}、引数の誤り。 */
class SubCommandResolutionTest extends CliTestSupport {

    @Test
    void returnsErrorWithUsage() {
        CliResult none = capture();
        assertThat(none.exitCode()).isEqualTo(8);
        assertThat(none.err()).contains("サブコマンドを指定してください").contains("count-lines").contains("fail-hard")
                .doesNotContain("not-command");

        for (String name : List.of("no-such", "Hello", "not-command")) {
            CliResult unknown = capture(name);
            assertThat(unknown.exitCode()).as(name).isEqualTo(8);
            assertThat(unknown.err()).as(name).contains("不明なサブコマンドです: " + name).contains("count-lines")
                    .doesNotContain("Hello, world!");
        }
    }

    @Test
    void excludesSubCommandBeanWithNonPascalCaseName() {
        // Bean 名 badName はサブコマンド名に変換できないので、一覧に出ない
        CliResult none = capture();
        assertThat(none.exitCode()).isEqualTo(8);
        assertThat(none.err()).contains("count-lines").doesNotContain("bad").doesNotContain("Bad");

        // bad-name の Bean 名は BadName なので、badName には届かない
        for (String name : List.of("bad-name", "badName", "badname")) {
            CliResult unknown = capture(name);
            assertThat(unknown.exitCode()).as(name).isEqualTo(8);
            assertThat(unknown.err()).as(name).contains("不明なサブコマンドです: " + name);
        }
    }

    @Test
    void rejectsArgumentsByDefault() {
        CliResult result = capture("fail-hard", "x=1");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("未定義の引数です: x").contains("引数: なし");
    }

    @Test
    void returnsErrorOnInvalidArguments() {
        CliResult unknown = capture("hello", "nme=x");
        assertThat(unknown.exitCode()).isEqualTo(8);
        assertThat(unknown.err()).contains("未定義の引数です: nme").contains("name=<文字列>").contains("times=<整数>");
        CliResult unconvertible = capture("hello", "times=two");
        assertThat(unconvertible.exitCode()).isEqualTo(8);
        assertThat(unconvertible.err()).contains("引数 times の値を 整数 として解釈できません: two");
        CliResult missing = capture("count-lines");
        assertThat(missing.exitCode()).isEqualTo(8);
        assertThat(missing.err()).contains("必須の引数がありません: file");
    }

    @Test
    void rejectsRunNameNotAcceptedOrInvalid() {
        CliResult notAccepted = capture("hello", "run-name=run-1");
        assertThat(notAccepted.exitCode()).isEqualTo(8);
        assertThat(notAccepted.err()).contains("未定義の引数です: run-name");

        CliResult slash = capture("warn", "run-name=a/b");
        assertThat(slash.exitCode()).isEqualTo(8);
        assertThat(slash.err()).contains("引数 run-name の値を 実行識別名 として解釈できません: a/b")
                .contains("run-name=<実行識別名>");

        CliResult empty = capture("warn", "run-name=");
        assertThat(empty.exitCode()).isEqualTo(8);
        assertThat(empty.err()).contains("引数 run-name の値を 実行識別名 として解釈できません: " + System.lineSeparator())
                .contains("run-name=<実行識別名>");
    }

    @Test
    void helpPrintsUsageToStandardOutput() {
        // help：全体の使い方を標準出力に出して 0。開始のログは出さない
        CliResult all = capture("help");
        assertThat(all.exitCode()).isZero();
        assertThat(all.out()).contains("サブコマンド:").contains("count-lines").containsPattern("help +使い方を出す")
                .doesNotContain("サブコマンドを開始します");
        assertThat(all.err()).doesNotContain("使い方:");

        // help <subcommand>：そのサブコマンドの使い方を標準出力に出して 0
        CliResult one = capture("help", "hello");
        assertThat(one.exitCode()).isZero();
        assertThat(one.out()).contains("使い方: java -jar <jar> [--spring.prop=value ...] hello [name=value ...]")
                .contains("name=<文字列>").contains("（省略時: world）").doesNotContain("Hello, world!");
    }

    @Test
    void helpRejectsUnknownOrTooManySubcommands() {
        CliResult unknown = capture("help", "no-such");
        assertThat(unknown.exitCode()).isEqualTo(8);
        assertThat(unknown.err()).contains("不明なサブコマンドです: no-such").contains("サブコマンド:");

        CliResult tooMany = capture("help", "hello", "count-lines");
        assertThat(tooMany.exitCode()).isEqualTo(8);
        assertThat(tooMany.err()).contains("help に指定できるサブコマンドは 1 つです: hello count-lines");
    }

    @Test
    void helpIsReservedForBuiltIn() {
        // Bean 名 Help のサブコマンドがあっても、組み込みの help が動き、一覧にも二重に出ない
        CliResult result = capture("help");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).doesNotContain("利用者の help");
        assertThat(result.out().lines().filter(line -> line.startsWith("  help "))).hasSize(1);

        CliResult helpHelp = capture("help", "help");
        assertThat(helpHelp.exitCode()).isZero();
        assertThat(helpHelp.out()).contains("サブコマンド:").doesNotContain("利用者の help");
    }
}
