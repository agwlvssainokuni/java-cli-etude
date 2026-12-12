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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * 中断（SIGTERM）を受け取ったときの動きを、別の JVM で CLI を起動し、実際にシグナルを送って確かめる。
 *
 * <p>Windows では {@link ProcessHandle#destroy()} がシャットダウンフックを動かさない（強制終了になる）ので、確かめない。
 */
@DisabledOnOs(value = OS.WINDOWS, disabledReason = "ProcessHandle#destroy がシャットダウンフックを動かさないため")
class ShutdownTest {

    @TempDir
    Path baseDir;

    /** 別の JVM の出力（標準出力と標準エラーをまとめたもの）を、行ごとに集める。 */
    private static final class Output {

        private final List<String> lines = new ArrayList<>();

        synchronized void add(String line) {
            lines.add(line);
            notifyAll();
        }

        synchronized void awaitLine(String text, long timeoutMillis) throws InterruptedException {
            long deadline = System.currentTimeMillis() + timeoutMillis;
            while (lines.stream().noneMatch(line -> line.contains(text))) {
                long rest = deadline - System.currentTimeMillis();
                if (rest <= 0) {
                    throw new AssertionError("出力に「" + text + "」が出ませんでした: " + lines);
                }
                wait(rest);
            }
        }

        synchronized String all() {
            return String.join("\n", lines);
        }
    }

    /** CLI を別の JVM で起動し、指定した行が出たら SIGTERM を送って、終了コードと出力を返す。 */
    private Result runAndTerminate(String... args) throws IOException, InterruptedException {
        return run(true, 60, args);
    }

    /** CLI を別の JVM で起動し、シグナルを送らずに終わるのを待って（上限 {@code timeoutSeconds} 秒）、終了コードと出力を返す。 */
    private Result runToEnd(long timeoutSeconds, String... args) throws IOException, InterruptedException {
        return run(false, timeoutSeconds, args);
    }

    private Result run(boolean terminate, long timeoutSeconds, String... args) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(ProcessHandle.current().info().command().orElse("java"));
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(ShutdownProbeApplication.class.getName());
        command.add("--cli.file-space.base-directory=" + baseDir);
        command.addAll(List.of(args));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        Output output = new Output();
        Thread reader = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    output.add(line);
                }
            } catch (IOException e) {
                output.add("読み取りの失敗: " + e);
            }
        });
        reader.start();
        try {
            if (terminate) {
                output.awaitLine("待機を始めます", 60_000);
                // Process#destroy は、シグナルを送ったあとに出力の流れを閉じてしまうので、シグナルだけを送る ProcessHandle を使う
                process.toHandle().destroy();
            }
            assertThat(process.waitFor(timeoutSeconds, TimeUnit.SECONDS)).as("%d 秒以内に終了した: %s", timeoutSeconds, output.all())
                    .isTrue();
            reader.join(10_000);
            return new Result(process.exitValue(), output.all());
        } finally {
            process.destroyForcibly();
        }
    }

    private record Result(int exitCode, String output) {
    }

    @Test
    void waitsForSubcommandAndExitsWithError() throws IOException, InterruptedException {
        Result result = runAndTerminate("wait-cancel");
        assertThat(result.exitCode()).as(result.output()).isEqualTo(8);
        assertThat(result.output()).contains("中断を受け取りました。サブコマンドが終わるのを待ちます（上限 PT10S）: wait-cancel")
                .contains("割り込みを受けました")
                .contains("中断を受け取りました")
                .contains("サブコマンドが中断されました: wait-cancel")
                .containsPattern("サブコマンドを終了します: wait-cancel ERROR\\(8\\) \\d+\\.\\d{3}s");
    }

    @Test
    void logsExceptionThrownByInterruptedSubcommand() throws IOException, InterruptedException {
        Result result = runAndTerminate("throw-on-cancel");
        assertThat(result.exitCode()).as(result.output()).isEqualTo(8);
        // 中断のあとの例外は、失敗（ERROR）ではなく中断の例外（WARN）として記録し、中断として終わる
        assertThat(result.output()).contains("WARN").contains("サブコマンドが中断で例外を投げました: throw-on-cancel")
                .contains("java.lang.InterruptedException")
                .contains("サブコマンドが中断されました: throw-on-cancel")
                .containsPattern("サブコマンドを終了します: throw-on-cancel ERROR\\(8\\) \\d+\\.\\d{3}s")
                .doesNotContain("サブコマンドが失敗しました");
    }

    @Test
    void leavesNoShutdownHookAfterError() throws IOException, InterruptedException {
        // Error で抜けても中断の受け取りの仕掛けを外すので、JVM の終了時に中断の扱いが動かない。
        // 残っていると、終了時にフックが待つ時間の上限（ここでは 60 秒）まで終わらないので、20 秒以内に終わることで確かめる
        // （Error で起動に失敗すると Spring Boot がログを片付けるので、フックのログでは確かめられない）
        Result result = runToEnd(20, "--cli.shutdown.grace-period=60s", "throw-error");
        assertThat(result.exitCode()).as(result.output()).isEqualTo(8);
        assertThat(result.output()).contains("致命的な誤り").doesNotContain("中断を受け取りました");
    }

    @Test
    void abandonsSubcommandAfterGracePeriod() throws IOException, InterruptedException {
        Result result = runAndTerminate("--cli.shutdown.grace-period=1s", "ignore-cancel");
        assertThat(result.exitCode()).as(result.output()).isEqualTo(8);
        assertThat(result.output()).contains("サブコマンドが PT1S 以内に終わらなかったので、打ち切ります: ignore-cancel")
                .doesNotContain("サブコマンドを終了します: ignore-cancel");
    }
}
