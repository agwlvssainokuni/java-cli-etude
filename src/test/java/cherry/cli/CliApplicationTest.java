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

import cherry.cli.core.ArgumentSpec;
import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.filespace.ExecutionContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;

/** コマンドラインから終了コードまでを、実際に Spring Boot を起動して確かめる。 */
@ExtendWith(OutputCaptureExtension.class)
class CliApplicationTest {

    @TempDir
    Path baseDir;

    /** テスト用のサブコマンド。コンポーネントスキャンの対象にしないよう、注釈を付けずに構成として渡す。 */
    static class ProbeCommands {

        static final List<String> bound = new ArrayList<>();

        @Bean("Warn")
        SubCommand warn() {
            return new SubCommand() {
                @Override
                public ArgumentSpec argumentSpec() {
                    return ArgumentSpec.builder().runName("実行識別名").optional().build();
                }

                @Override
                public ExitStatus execute(CommandContext context) {
                    bound.add(ExecutionContext.FUNCTION_ID.get());
                    bound.add(ExecutionContext.RUN_NAME.isBound() ? ExecutionContext.RUN_NAME.get() : "-");
                    bound.add(context.runName().orElse("-"));
                    return ExitStatus.WARNING;
                }
            };
        }

        @Bean("FailHard")
        SubCommand failHard() {
            // argumentSpec() は既定（引数なし）のまま
            return _ -> {
                throw new IllegalStateException("boom");
            };
        }

        @Bean("NotCommand")
        String notCommand() {
            return "x";
        }
    }

    /** ファイル領域の設定（一時ディレクトリを基底ディレクトリにし、count-lines の領域を置く）を付けて実行する。 */
    private int run(String... args) {
        return runWithoutFileSpace(concat(new String[] {
            "--cli.file-space.base-directory=" + baseDir,
            "--cli.file-space.spaces.count-lines=functions/count-lines",
        }, args));
    }

    /** ファイル領域の設定を付けずに実行する（application.yml の既定値 clidata が使われる）。 */
    private static int runWithoutFileSpace(String... args) {
        return CliApplication.run(new Class<?>[] {CliApplication.class, ProbeCommands.class}, args);
    }

    @Test
    void runsSubcommandWithArguments(CapturedOutput output) {
        assertThat(run("hello", "name=CLI")).isZero();
        assertThat(output.getOut()).contains("Hello, CLI!");
    }

    @Test
    void separatesSpringParametersFromSubcommandArguments(CapturedOutput output) {
        assertThat(run("--logging.level.cherry.cli=warn", "hello", "--spring.main.lazy-initialization=true", "name=x"))
                .isZero();
        assertThat(output.getOut()).contains("Hello, x!");
    }

    @Test
    void returnsWarningAndBindsFunctionIdAndRunName() {
        ProbeCommands.bound.clear();
        assertThat(run("warn", "run-name=run-1")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "run-1", "run-1");

        ProbeCommands.bound.clear();
        assertThat(run("warn")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "-", "-");
    }

    @Test
    void rejectsRunNameNotAcceptedOrInvalid(CapturedOutput output) {
        assertThat(run("hello", "run-name=run-1")).isEqualTo(8);
        assertThat(output.getErr()).contains("未定義の引数です: run-name");
        assertThat(run("warn", "run-name=a/b")).isEqualTo(8);
        assertThat(run("warn", "run-name=")).isEqualTo(8);
        assertThat(output.getErr()).contains("実行識別名 として解釈できません").contains("run-name=<実行識別名>");
    }

    @Test
    void countsLinesInRunSpace() throws IOException {
        Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Path run1 = Files.createDirectories(baseDir.resolve("runs/count-lines/run-1"));
        Files.writeString(run1.resolve("in.txt"), "a\nb\n");
        String[] spring = {
            "--cli.file-space.run-spaces[0].function-id=count-lines",
            "--cli.file-space.run-spaces[0].run-name=run-1",
            "--cli.file-space.run-spaces[0].sub-path=runs/count-lines/run-1",
        };

        assertThat(run(concat(spring, "count-lines", "file=in.txt", "output=out.txt", "run-name=run-1"))).isZero();
        assertThat(Files.readString(run1.resolve("out.txt"), StandardCharsets.UTF_8)).isEqualTo("2\n");
        // 実行識別名がなければ機能ID 領域を見るので、ファイルがない
        assertThat(run(concat(spring, "count-lines", "file=in.txt"))).isEqualTo(8);
        // 設定にない実行識別名の実行領域は使えない
        assertThat(run(concat(spring, "count-lines", "file=in.txt", "run-name=run-2"))).isEqualTo(8);
    }

    @Test
    void returnsErrorOnException(CapturedOutput output) {
        assertThat(run("fail-hard")).isEqualTo(8);
        assertThat(output).contains("boom");
    }

    @Test
    void rejectsArgumentsByDefault(CapturedOutput output) {
        assertThat(run("fail-hard", "x=1")).isEqualTo(8);
        assertThat(output.getErr()).contains("未定義の引数です: x").contains("引数: なし");
    }

    @Test
    void returnsErrorWithUsage(CapturedOutput output) {
        assertThat(run()).isEqualTo(8);
        assertThat(output.getErr()).contains("サブコマンドを指定してください").contains("count-lines").contains("fail-hard")
                .doesNotContain("not-command");

        assertThat(run("no-such")).isEqualTo(8);
        assertThat(run("Hello")).isEqualTo(8);
        assertThat(run("not-command")).isEqualTo(8);
        assertThat(output.getErr()).contains("不明なサブコマンドです: no-such");
    }

    @Test
    void runsSubcommandWithTypedArguments(CapturedOutput output) {
        assertThat(run("hello", "name=T", "times=2")).isZero();
        assertThat(output.getOut()).containsSubsequence("Hello, T!", "Hello, T!");
    }

    @Test
    void returnsErrorOnInvalidArguments(CapturedOutput output) {
        assertThat(run("hello", "nme=x")).isEqualTo(8);
        assertThat(output.getErr()).contains("未定義の引数です: nme").contains("name=<文字列>").contains("times=<整数>");
        assertThat(run("hello", "times=two")).isEqualTo(8);
        assertThat(output.getErr()).contains("引数 times の値を 整数 として解釈できません: two");
        assertThat(run("count-lines")).isEqualTo(8);
        assertThat(output.getErr()).contains("必須の引数がありません: file");
    }

    @Test
    void countsLinesInFileSpace(CapturedOutput output) throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\nc\n");
        Files.writeString(own.resolve("empty.txt"), "");

        assertThat(run("count-lines", "file=in.txt", "output=out/result.txt")).isZero();
        assertThat(Files.readString(own.resolve("out/result.txt"), StandardCharsets.UTF_8)).isEqualTo("3\n");

        assertThat(run("count-lines", "file=empty.txt")).isEqualTo(4);
        assertThat(run("count-lines", "file=missing.txt")).isEqualTo(8);
        assertThat(run("count-lines", "file=../outside.txt")).isEqualTo(8);
        assertThat(output).contains("InvalidSpacePathException");
    }

    @Test
    void failsToStartWhenBaseDirectoryIsBlank(CapturedOutput output) {
        assertThat(runWithoutFileSpace("--cli.file-space.base-directory=", "hello")).isEqualTo(8);
        assertThat(output).contains("ファイル領域が設定されていません").doesNotContain("Hello, world!");
        assertThat(runWithoutFileSpace("--cli.file-space.base-directory= ", "hello")).isEqualTo(8);
    }

    @Test
    void failsToStartWhenBaseDirectoryIsMissing() {
        assertThat(runWithoutFileSpace("--cli.file-space.base-directory=" + baseDir.resolve("missing"), "hello"))
                .isEqualTo(8);
    }

    private static String[] concat(String[] head, String... tail) {
        String[] all = new String[head.length + tail.length];
        System.arraycopy(head, 0, all, 0, head.length);
        System.arraycopy(tail, 0, all, head.length, tail.length);
        return all;
    }
}
