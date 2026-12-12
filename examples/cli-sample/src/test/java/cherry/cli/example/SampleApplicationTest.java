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

package cherry.cli.example;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.cli.core.testing.CliResult;
import cherry.cli.core.testing.CliTester;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * 事例のアプリケーションを、仕組みが配るテストの道具（{@link CliTester}）で実際に起動して確かめる。
 *
 * <p>仕組みそのもの（引数の検証・終了コード・ファイル領域の設定など）は、仕組みのビルドのテストで確かめている。
 * ここでは、事例のサブコマンド（{@code hello}・{@code count-lines}）の振る舞いと、{@code application.yml} の設定で動くことを確かめる。
 */
class SampleApplicationTest {

    @TempDir
    Path baseDir;

    /** 一時ディレクトリを基底ディレクトリにし、count-lines の機能ID 領域を置いた道具。 */
    private CliTester cli() {
        return CliTester.of(SampleApplication.class).baseDirectory(baseDir)
                .property("cli.file-space.spaces.count-lines", "functions/count-lines");
    }

    @Test
    void listsSampleSubcommands() {
        CliResult result = cli().run();
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("サブコマンドを指定してください")
                .containsPattern("count-lines +ファイルの行数を数える")
                .containsPattern("hello +挨拶を出す");
    }

    @Test
    void helloGreetsWithDefaults() {
        CliResult result = cli().run("hello");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out().lines()).containsOnlyOnce("Hello, world!");
        // application.yml の logging.level.cherry.cli: info により、開始・終了のログが出る
        assertThat(result.out()).contains("サブコマンドを開始します: hello {name=world, times=1}")
                .contains("サブコマンドを終了します: hello NORMAL(0)");
    }

    @Test
    void helloRepeatsGivenTimes() {
        CliResult result = cli().run("hello", "name=CLI", "times=3");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out().lines().filter("Hello, CLI!"::equals)).hasSize(3);
    }

    @Test
    void helloRejectsNonPositiveTimes() {
        CliResult result = cli().run("hello", "times=0");
        assertThat(result.exitCode()).isEqualTo(8);
        // 値の制約（min(1)）に合わないので、引数の誤りとして使い方を出す
        assertThat(result.err()).contains("引数 times の値が条件（1 以上）に合いません: 0")
                .contains("times=<整数>").contains("（省略時: 1、1 以上）");
        assertThat(result.out()).doesNotContain("Hello,");
    }

    @Test
    void countLinesInFunctionSpace() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\nc\n");
        Files.writeString(own.resolve("empty.txt"), "");

        CliResult counted = cli().run("count-lines", "file=in.txt", "output=out/result.txt");
        assertThat(counted.exitCode()).isZero();
        assertThat(counted.out().lines()).contains("3");
        assertThat(Files.readString(own.resolve("out/result.txt"), StandardCharsets.UTF_8)).isEqualTo("3\n");

        CliResult empty = cli().run("count-lines", "file=empty.txt");
        assertThat(empty.exitCode()).isEqualTo(4);
        assertThat(empty.out().lines()).contains("0");

        CliResult missing = cli().run("count-lines", "file=missing.txt");
        assertThat(missing.exitCode()).isEqualTo(8);
        assertThat(missing.out()).contains("サブコマンドが失敗しました: count-lines");
    }

    @Test
    void countLinesWithEncoding() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        // U+0A0A は UTF-16BE で 0x0A 0x0A になる。UTF-16BE で読めば 1 行、UTF-8 で読めば改行が 3 つで 3 行
        Files.writeString(own.resolve("utf16.txt"), "ਊ\n", StandardCharsets.UTF_16BE);

        CliResult utf16 = cli().run("count-lines", "file=utf16.txt", "encoding=UTF-16BE", "output=out.txt");
        assertThat(utf16.exitCode()).isZero();
        assertThat(utf16.out().lines()).contains("1");
        assertThat(Files.readAllBytes(own.resolve("out.txt"))).isEqualTo("1\n".getBytes(StandardCharsets.UTF_16BE));

        CliResult utf8 = cli().run("count-lines", "file=utf16.txt");
        assertThat(utf8.exitCode()).isZero();
        assertThat(utf8.out().lines()).contains("3");
    }

    @Test
    void countLinesInRunSpace() throws IOException {
        Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Path run1 = Files.createDirectories(baseDir.resolve("runs/count-lines/run-1"));
        Files.writeString(run1.resolve("in.txt"), "a\nb\n");

        assertThat(cli().run("--cli.file-space.run-spaces[0].function-id=count-lines",
                "--cli.file-space.run-spaces[0].run-name=run-1",
                "--cli.file-space.run-spaces[0].sub-path=runs/count-lines/run-1",
                "count-lines", "file=in.txt", "output=out.txt", "run-name=run-1").exitCode()).isZero();
        assertThat(Files.readString(run1.resolve("out.txt"), StandardCharsets.UTF_8)).isEqualTo("2\n");
    }

    @Test
    void countLinesDryRunDoesNotWrite() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\n");

        CliResult result = cli().run("count-lines", "file=in.txt", "output=out.txt", "dry-run=true");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out().lines()).contains("2", "dry-run のため書きません: out.txt");
        assertThat(result.out()).contains("サブコマンドを開始します（dry-run）: count-lines");
        assertThat(own.resolve("out.txt")).doesNotExist();
    }
}
