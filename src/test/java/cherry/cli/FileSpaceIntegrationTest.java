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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** ファイル領域：窓口の開閉と一時領域、機能ID 領域・実行領域・共用領域と許可ルールの設定。 */
class FileSpaceIntegrationTest extends CliTestSupport {

    /** 一時領域のルート（既定のサブパス temp）の中にある、払い出された一時領域。 */
    List<Path> tempSpaces() throws IOException {
        try (Stream<Path> children = Files.list(baseDir.resolve("temp"))) {
            return children.toList();
        }
    }

    /** 共用領域 exchange（share が使える）と、機能ID share・other の領域を置く設定。 */
    static String[] sharedSpaceConfig(String functionId, String... more) {
        return concat(new String[] {
            "--cli.file-space.spaces.share=functions/share",
            "--cli.file-space.spaces.other=functions/other",
            "--cli.file-space.shared-spaces.exchange.sub-path=shared/exchange",
            "--cli.file-space.shared-spaces.exchange.function-ids[0]=" + functionId,
        }, more);
    }

    @Test
    void closesFileSpaceManagerAfterSubcommand() throws IOException {
        ProbeCommands.bound.clear();
        assertThat(run("temp")).isZero();
        assertThat(ProbeCommands.bound).containsExactly("written:1");
        assertThat(tempSpaces()).isEmpty();

        // 例外で終わっても閉じる
        ProbeCommands.bound.clear();
        CliResult failed = capture("temp", "fail=true");
        assertThat(failed.exitCode()).isEqualTo(8);
        assertThat(failed.all()).contains("一時領域に書いたあとの失敗");
        assertThat(ProbeCommands.bound).containsExactly("written:1");
        assertThat(tempSpaces()).isEmpty();
    }

    @Test
    void usesTempSpaceSubPathFromConfiguration() throws IOException {
        Path custom = baseDir.resolve("work/tmp");
        ProbeCommands.bound.clear();
        ProbeCommands.observedTempRoot = custom;
        try {
            assertThat(run("--cli.file-space.temp-space=work/tmp", "temp")).isZero();
        } finally {
            ProbeCommands.observedTempRoot = null;
        }
        // 実行中は、設定したサブパスの下に一時領域が 1 つあり、終了後は残らない
        assertThat(ProbeCommands.bound).containsExactly("written:1", "onDisk:1");
        try (Stream<Path> children = Files.list(custom)) {
            assertThat(children).isEmpty();
        }
        assertThat(baseDir.resolve("temp")).doesNotExist();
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
        CliResult withoutRunName = capture(concat(spring, "count-lines", "file=in.txt"));
        assertThat(withoutRunName.exitCode()).isEqualTo(8);
        assertThat(withoutRunName.all()).contains("ファイルを開けません: ");
        // 設定にない実行識別名の実行領域は使えない
        CliResult undefinedRun = capture(concat(spring, "count-lines", "file=in.txt", "run-name=run-2"));
        assertThat(undefinedRun.exitCode()).isEqualTo(8);
        assertThat(undefinedRun.all()).contains("設定にない実行領域です: count-lines/run-2");
    }

    @Test
    void countsLinesInFileSpace() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\nc\n");
        Files.writeString(own.resolve("empty.txt"), "");

        CliResult counted = capture("count-lines", "file=in.txt", "output=out/result.txt");
        assertThat(counted.exitCode()).isZero();
        assertThat(counted.out().lines()).contains("3");
        assertThat(Files.readString(own.resolve("out/result.txt"), StandardCharsets.UTF_8)).isEqualTo("3\n");

        assertThat(run("count-lines", "file=empty.txt")).isEqualTo(4);

        CliResult missing = capture("count-lines", "file=missing.txt");
        assertThat(missing.exitCode()).isEqualTo(8);
        assertThat(missing.all()).contains("ファイルを開けません: ");

        CliResult outside = capture("count-lines", "file=../outside.txt");
        assertThat(outside.exitCode()).isEqualTo(8);
        assertThat(outside.all()).contains("InvalidSpacePathException");
    }

    @Test
    void countsLinesWithEncoding() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        // U+0A0A は UTF-16BE で 0x0A 0x0A になる。UTF-16BE で読めば 1 行、UTF-8 で読めば改行が 3 つで 3 行
        Files.writeString(own.resolve("utf16.txt"), "\u0A0A\n", StandardCharsets.UTF_16BE);

        CliResult utf16 = capture("count-lines", "file=utf16.txt", "encoding=UTF-16BE", "output=out.txt");
        assertThat(utf16.exitCode()).isZero();
        assertThat(utf16.out().lines()).contains("1");
        // 出力のファイルも同じ文字コードで書く
        assertThat(Files.readAllBytes(own.resolve("out.txt"))).isEqualTo("1\n".getBytes(StandardCharsets.UTF_16BE));

        CliResult utf8 = capture("count-lines", "file=utf16.txt");
        assertThat(utf8.exitCode()).isZero();
        assertThat(utf8.out().lines()).contains("3");
    }

    @Test
    void usesSharedSpaceAndTransferRuleFromConfiguration() throws IOException {
        String[] config = sharedSpaceConfig("share",
                "--cli.file-space.transfers[0].from=share",
                "--cli.file-space.transfers[0].to=other",
                "--cli.file-space.transfers[0].actions[0]=copy");

        assertThat(run(concat(config, "share"))).isZero();
        assertThat(Files.readString(baseDir.resolve("shared/exchange/a.txt"), StandardCharsets.UTF_8))
                .isEqualTo("shared");
        assertThat(Files.readString(baseDir.resolve("functions/other/a.txt"), StandardCharsets.UTF_8))
                .isEqualTo("shared");
    }

    @Test
    void rejectsCopyWithoutMatchingTransferRule() {
        // 許可ルールがない
        CliResult noRule = capture(concat(sharedSpaceConfig("share"), "share"));
        assertThat(noRule.exitCode()).isEqualTo(8);
        assertThat(noRule.all()).contains("の許可ルールがありません: share -> other");
        assertThat(baseDir.resolve("shared/exchange/a.txt")).exists();
        assertThat(baseDir.resolve("functions/other/a.txt")).doesNotExist();

        // 許可ルールはあるが、操作が move だけ
        CliResult moveOnly = capture(concat(sharedSpaceConfig("share",
                "--cli.file-space.transfers[0].from=share",
                "--cli.file-space.transfers[0].to=other",
                "--cli.file-space.transfers[0].actions[0]=move"), "share"));
        assertThat(moveOnly.exitCode()).isEqualTo(8);
        assertThat(moveOnly.all()).contains("の許可ルールがありません: share -> other");
        assertThat(baseDir.resolve("functions/other/a.txt")).doesNotExist();
    }

    @Test
    void failsToStartWhenSharedSpaceFunctionIdsOmitted() {
        // function-ids を書かなければ空のリストになり、基盤の設定の検査で起動に失敗する（書き漏れに気づける）
        CliResult result = capture("--cli.file-space.spaces.share=functions/share",
                "--cli.file-space.spaces.other=functions/other",
                "--cli.file-space.shared-spaces.exchange.sub-path=shared/exchange", "share");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("共用領域 exchange の使ってよい機能ID が空です")
                .doesNotContain("サブコマンドを開始します");
        assertThat(baseDir.resolve("shared/exchange/a.txt")).doesNotExist();
    }

    @Test
    void rejectsSharedSpaceNotAllowedForFunctionId() {
        CliResult result = capture(concat(sharedSpaceConfig("other"), "share"));
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("共用領域 exchange の使用は許可されていません（機能ID: share）");
        assertThat(baseDir.resolve("shared/exchange/a.txt")).doesNotExist();
    }
}
