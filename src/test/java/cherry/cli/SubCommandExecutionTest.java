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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** サブコマンドの実行：終了コード、出力、開始・終了・失敗のログ、機能ID と実行識別名の束縛、秘密の値、{@code dry-run}。 */
class SubCommandExecutionTest extends CliTestSupport {

    @Test
    void runsSubcommandWithArguments() {
        CliResult result = capture("hello", "name=CLI");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("Hello, CLI!");
    }

    @Test
    void runsSubcommandWithTypedArguments() {
        CliResult result = capture("hello", "name=T", "times=2");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).containsSubsequence("Hello, T!", "Hello, T!");
    }

    @Test
    void logsStartWithArgumentsAndEndWithStatus() {
        // 開始のログには、指定した引数と省略時の値を、終了のログには、終了状態と終了コードを出す
        CliResult normal = capture("hello", "name=CLI");
        assertThat(normal.out()).contains("サブコマンドを開始します: hello {name=CLI, times=1}")
                .containsPattern("サブコマンドを終了します: hello NORMAL\\(0\\) \\d+\\.\\d{3}s");

        CliResult warning = capture("warn", "run-name=run-1");
        assertThat(warning.out()).contains("サブコマンドを開始します: warn {run-name=run-1}")
                .contains("サブコマンドを終了します: warn WARNING(4)");

        CliResult error = capture("fail-hard");
        assertThat(error.out()).contains("サブコマンドを開始します: fail-hard {}")
                .contains("サブコマンドが失敗しました: fail-hard")
                .contains("サブコマンドを終了します: fail-hard ERROR(8)");

        // 引数の誤りでは、サブコマンドを開始しない
        CliResult invalid = capture("hello", "nme=x");
        assertThat(invalid.out()).doesNotContain("サブコマンドを開始します");
    }

    @Test
    void separatesSpringParametersFromSubcommandArguments() {
        CliResult result = capture("--logging.level.cherry.cli=warn", "hello", "--spring.main.lazy-initialization=true",
                "name=x");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("Hello, x!");
    }

    @Test
    void returnsWarningAndBindsFunctionIdAndRunName() {
        ProbeCommands.bound.clear();
        assertThat(run("warn", "run-name=run-1")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "run-1", "run-1");

        ProbeCommands.bound.clear();
        assertThat(run("warn")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "-", "-");
    }

    @Test
    void returnsErrorOnException() {
        CliResult result = capture("fail-hard");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("boom");
    }

    @Test
    void returnsErrorOnErrorThrown() {
        CliResult result = capture("throw-error");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("致命的な誤り");
    }

    @Test
    void helloReturnsErrorOnNonPositiveTimes() {
        CliResult result = capture("hello", "times=0");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("times は 1 以上にしてください: 0");
        assertThat(result.out()).doesNotContain("Hello,").contains("サブコマンドを終了します: hello ERROR(8)");
    }

    @Test
    void returnsErrorWithoutUsageWhenConverterReturnsNull() {
        CliResult result = capture("null-type", "v=x");
        assertThat(result.exitCode()).isEqualTo(8);
        // プログラムの誤りなので、利用者向けの「解釈できません」と使い方は出さず、異常終了として記録する
        assertThat(result.all()).contains("型 壊れた型 の変換の関数が null を返しました");
        assertThat(result.err()).doesNotContain("解釈できません").doesNotContain("使い方:");
        assertThat(result.out()).doesNotContain("サブコマンドを開始します: null-type");
    }

    @Test
    void masksSensitiveArgumentsInLogs() {
        ProbeCommands.bound.clear();
        CliResult result = capture("secret", "user=u", "token=t0k3n");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("サブコマンドを開始します: secret {user=u, token=***}");
        assertThat(result.all()).doesNotContain("t0k3n");
        // サブコマンドは、指定した値を受け取る
        assertThat(ProbeCommands.bound).containsExactly("t0k3n");
    }

    @Test
    void dryRunIsPassedToSubcommandAndLogged() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\n");

        CliResult dryRun = capture("count-lines", "file=in.txt", "output=out.txt", "dry-run=true");
        assertThat(dryRun.exitCode()).isZero();
        assertThat(dryRun.out()).contains("サブコマンドを開始します（dry-run）: count-lines {file=in.txt, output=out.txt, dry-run=true, encoding=UTF-8}");
        assertThat(own.resolve("out.txt")).doesNotExist();

        // 省略すれば false で、書き込む
        CliResult normal = capture("count-lines", "file=in.txt", "output=out.txt");
        assertThat(normal.out()).contains("サブコマンドを開始します: count-lines {file=in.txt, output=out.txt, encoding=UTF-8, dry-run=false}");
        assertThat(own.resolve("out.txt")).hasContent("2");

        // 宣言していないサブコマンドは受け取らない
        CliResult undeclared = capture("hello", "dry-run=true");
        assertThat(undeclared.exitCode()).isEqualTo(8);
        assertThat(undeclared.err()).contains("未定義の引数です: dry-run");
    }

    @Test
    void reportsNoCancellationDuringNormalRun() {
        ProbeCommands.bound.clear();
        assertThat(run("cancellation")).isZero();
        // 中断を受け取っていなければ、isCancelled() は false
        assertThat(ProbeCommands.bound).containsExactly("cancelled:false");
    }
}
