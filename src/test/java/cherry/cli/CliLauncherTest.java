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

import cherry.cli.core.CliLauncher;
import cherry.cli.core.testing.CliResult;
import cherry.cli.core.testing.CliTester;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * 起動の形（{@link cherry.cli.core.CliLauncher} の入口、構成クラス、コンポーネントスキャン）と、起動の失敗（ファイル領域の設定の誤り）。
 */
class CliLauncherTest extends CliTestSupport {

    /** ファイル領域の設定（一時ディレクトリを基底ディレクトリにする）を付けた引数。 */
    String[] withBaseDirectory(String... args) {
        return concat(new String[] {"--cli.file-space.base-directory=" + baseDir}, args);
    }

    /** {@link #cliWithoutFileSpace()} で実行し、その実行の終了コードと出力を取る。 */
    static CliResult captureWithoutFileSpace(String... args) {
        return cliWithoutFileSpace().run(args);
    }

    /** テスト用のサブコマンドを取り込んだアプリケーション（構成クラス 1 つで起動する形の確認に使う）。 */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(ProbeCommands.class)
    static class ProbeApplication {
    }

    /** 仕組みのパッケージ（cherry.cli.core）までコンポーネントスキャンするアプリケーション。 */
    @SpringBootApplication(scanBasePackages = "cherry.cli.core")
    @Import(ProbeCommands.class)
    static class ScanningApplication {
    }

    @Test
    void failsToStartWhenBaseDirectoryIsBlank() {
        for (String blank : List.of("", " ")) {
            CliResult result = captureWithoutFileSpace("--cli.file-space.base-directory=" + blank, "hello");
            assertThat(result.exitCode()).as("[%s]", blank).isEqualTo(8);
            assertThat(result.all()).as("[%s]", blank).contains("ファイル領域が設定されていません")
                    .doesNotContain("Hello, world!");
        }
    }

    @Test
    void failsToStartWithoutFileSpaceConfiguration() {
        CliResult result = captureWithoutFileSpace("hello");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("ファイル領域が設定されていません").doesNotContain("Hello, world!");
    }

    @Test
    void failsToStartWhenBaseDirectoryIsMissing() {
        CliResult result = captureWithoutFileSpace(
                "--cli.file-space.base-directory=" + baseDir.resolve("missing"), "hello");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("基底ディレクトリ app が存在しないか、ディレクトリではありません")
                .doesNotContain("Hello, world!");
    }

    @Test
    void failsToStartWhenOnlyBaseDirectoryIsOmitted() {
        // ファイル領域の設定はあるが、基底ディレクトリだけを書き忘れた
        CliResult result = captureWithoutFileSpace("--cli.file-space.spaces.count-lines=functions/count-lines", "hello");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("ファイル領域が設定されていません").doesNotContain("Hello, world!");
    }

    @Test
    void failsToStartOnInvalidFileSpaceConfiguration() {
        // 許可ルールの操作名の誤り（設定を読み込めない）
        CliResult badAction = capture("--cli.file-space.transfers[0].from=a", "--cli.file-space.transfers[0].to=b",
                "--cli.file-space.transfers[0].actions[0]=copyy", "hello");
        assertThat(badAction.exitCode()).isEqualTo(8);
        assertThat(badAction.all()).contains("APPLICATION FAILED TO START").contains("cli.file-space.transfers[0].actions[0]")
                .doesNotContain("Hello, world!");

        // 実行領域のサブパスの書き忘れ（基盤の設定の検査）
        CliResult noSubPath = capture("--cli.file-space.run-spaces[0].function-id=count-lines",
                "--cli.file-space.run-spaces[0].run-name=r1", "hello");
        assertThat(noSubPath.exitCode()).isEqualTo(8);
        assertThat(noSubPath.all()).contains("実行領域 count-lines/r1 のサブパスが null です").doesNotContain("Hello, world!");
    }

    @Test
    void runsWithSingleApplicationClass() {
        // CliTester は構成クラスの配列の形で起動するので、1 クラス版は CliLauncher を直接呼ぶ（出力の代わりに記録で確かめる）
        ProbeCommands.bound.clear();
        assertThat(CliLauncher.run(ProbeApplication.class, withBaseDirectory("warn"))).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "-", "-");
    }

    @Test
    void runsOnceEvenWhenCorePackagesAreScanned() {
        CliResult result = CliTester.of(ScanningApplication.class).baseDirectory(baseDir).run("hello", "name=scan");
        assertThat(result.exitCode()).isZero();
        // 自動構成のクラスはコンポーネントスキャンから外れるので、Runner は 1 つだけで、サブコマンドは 1 回だけ動く
        assertThat(result.out().lines().filter("Hello, scan!"::equals)).hasSize(1);
        assertThat(result.out().lines().filter(line -> line.contains("サブコマンドを開始します: hello"))).hasSize(1);
    }
}
