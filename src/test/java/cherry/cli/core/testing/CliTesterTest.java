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

package cherry.cli.core.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.ArgumentSpec;
import cherry.cli.core.CommandContext;
import java.io.PrintStream;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

class CliTesterTest {

    @TempDir
    Path baseDir;

    /** テスト用のアプリケーション。echo は、標準出力と標準エラーに書いて警告を返す。 */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class EchoApplication {

        @Bean("Echo")
        SubCommand echo() {
            return new SubCommand() {
                @Override
                public ArgumentSpec argumentSpec() {
                    return ArgumentSpec.builder().string("text", "出す文字列").build();
                }

                @Override
                public ExitStatus execute(CommandContext context) {
                    String text = context.arguments().getString("text");
                    System.out.println("out:" + text);
                    System.err.println("err:" + text);
                    return ExitStatus.WARNING;
                }
            };
        }
    }

    @Test
    void capturesExitCodeAndEachStream() {
        CliResult result = CliTester.of(EchoApplication.class).baseDirectory(baseDir).run("echo", "text=日本語");
        assertThat(result.exitCode()).isEqualTo(4);
        assertThat(result.out()).contains("out:日本語").doesNotContain("err:");
        assertThat(result.err()).contains("err:日本語").doesNotContain("out:");
        assertThat(result.all()).contains("out:日本語").contains("err:日本語");
        // ログも標準出力に入る
        assertThat(result.out()).contains("サブコマンドを開始します: echo {text=日本語}");
    }

    @Test
    void capturesOnlyThatRun() {
        CliTester tester = CliTester.of(EchoApplication.class).baseDirectory(baseDir);
        tester.run("echo", "text=first");
        CliResult second = tester.run("echo", "text=second");
        assertThat(second.out()).contains("out:second").doesNotContain("out:first");
    }

    @Test
    void passesPropertiesBeforeArguments() {
        // 基底ディレクトリがなければ起動に失敗する
        CliResult missing = CliTester.of(EchoApplication.class).run("echo", "text=x");
        assertThat(missing.exitCode()).isEqualTo(8);
        assertThat(missing.all()).contains("ファイル領域が設定されていません");

        // 任意のパラメータ（ここではログのレベル）を渡せる
        CliResult quiet = CliTester.of(EchoApplication.class).baseDirectory(baseDir)
                .property("logging.level.cherry.cli", "warn").run("echo", "text=x");
        assertThat(quiet.exitCode()).isEqualTo(4);
        assertThat(quiet.out()).contains("out:x").doesNotContain("サブコマンドを開始します");
    }

    @Test
    void keepsEachInstanceUnchanged() {
        CliTester base = CliTester.of(EchoApplication.class);
        CliTester withBaseDirectory = base.baseDirectory(baseDir);
        assertThat(withBaseDirectory.run("echo", "text=x").exitCode()).isEqualTo(4);
        // 元のインスタンスは基底ディレクトリを持たない
        assertThat(base.run("echo", "text=x").exitCode()).isEqualTo(8);
    }

    @Test
    void restoresStandardStreams() {
        PrintStream out = System.out;
        PrintStream err = System.err;
        CliTester.of(EchoApplication.class).baseDirectory(baseDir).run("echo", "text=x");
        assertThat(System.out).isSameAs(out);
        assertThat(System.err).isSameAs(err);
    }

    @Test
    void requiresApplicationClass() {
        assertThatThrownBy(CliTester::of).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("構成クラスを 1 つ以上指定してください");
    }
}
