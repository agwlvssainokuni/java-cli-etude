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

package cherry.cli.core.runner;

import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.ArgumentException;
import cherry.cli.core.argument.Arguments;
import cherry.filespace.ExecutionContext;
import cherry.filespace.FileSpaceManager;
import cherry.filespace.FileSpaces;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;

/**
 * コマンドラインで指定されたサブコマンドを実行し、終了コードを保持する。
 *
 * <p>Spring Boot の non-option 引数（{@code --} で始まらない引数）の先頭をサブコマンド名、残りを
 * サブコマンドの引数（{@code name=value}）とする。{@code --aaa.bbb=ccc} の形の引数は Spring Boot のパラメータであり、
 * ここでは扱わない。
 *
 * <p>処理の流れ：
 * <ol>
 *   <li>サブコマンド名（kebab-case）で {@link SubCommand} の Bean を引く（{@link SubCommandRegistry}）
 *   <li>{@link SubCommand#argumentSpec()} で引数を解析・検証する
 *   <li>機能ID（= サブコマンド名）と、実行識別名（サブコマンドが受け取る場合の {@code run-name=...}）を束縛して実行する
 * </ol>
 * サブコマンド名がない、該当する Bean がない、引数が仕様に合わない場合は、使い方（{@link UsagePrinter}）を標準エラーに出して
 * {@link ExitStatus#ERROR} にする。実行中の例外は記録して {@link ExitStatus#ERROR} にする。
 *
 * <p>実行中に中断（Ctrl+C・SIGTERM）を受け取ると、サブコマンドに中断を要求し（{@link cherry.cli.core.CommandContext#isCancelled()}・
 * 割り込み）、終わるのを待ってから（上限は {@code cli.shutdown.grace-period}）、終了コード {@link ExitStatus#ERROR} で JVM を止める。
 *
 * <p>開始のログには引数（秘密の値は伏せる）を、終了のログには終了状態・終了コード・経過時間を出す。
 *
 * <p>組み込みのサブコマンド {@code help} は、使い方を標準出力に出して {@link ExitStatus#NORMAL} にする
 * （{@code help} は全体の使い方、{@code help <subcommand>} はそのサブコマンドの使い方）。開始・終了のログは出さない。
 *
 * <p>Bean は自動構成（{@link SubCommandRunnerConfiguration}）が登録する。
 */
public class SubCommandRunner implements ApplicationRunner, ExitCodeGenerator {

    private static final Logger log = LoggerFactory.getLogger(SubCommandRunner.class);

    private final SubCommandRegistry registry;
    private final FileSpaces fileSpaces;
    private final Duration gracePeriod;
    private ExitStatus exitStatus = ExitStatus.ERROR;

    /**
     * Runner を作る。
     *
     * @param registry サブコマンドの台帳
     * @param fileSpaces ファイル領域
     * @param gracePeriod 中断を受け取ってから、サブコマンドが終わるのを待つ時間の上限
     */
    SubCommandRunner(SubCommandRegistry registry, FileSpaces fileSpaces, Duration gracePeriod) {
        this.registry = registry;
        this.fileSpaces = fileSpaces;
        this.gracePeriod = gracePeriod;
    }

    @Override
    public void run(ApplicationArguments args) {
        exitStatus = execute(args.getNonOptionArgs());
    }

    @Override
    public int getExitCode() {
        return exitStatus.code();
    }

    /**
     * サブコマンドを実行する。
     *
     * @param nonOptionArgs Spring Boot の non-option 引数（サブコマンド名と、その引数）
     * @return 終了状態
     */
    private ExitStatus execute(List<String> nonOptionArgs) {
        PrintStream err = System.err;
        UsagePrinter usage = new UsagePrinter(err);
        if (nonOptionArgs.isEmpty()) {
            return usageError("サブコマンドを指定してください。");
        }
        String name = nonOptionArgs.getFirst();
        if (SubCommandRegistry.HELP.equals(name)) {
            return help(nonOptionArgs.subList(1, nonOptionArgs.size()));
        }
        Optional<SubCommand> found = registry.find(name);
        if (found.isEmpty()) {
            return usageError("不明なサブコマンドです: " + name);
        }
        SubCommand command = found.get();

        Arguments arguments;
        try {
            arguments = command.argumentSpec().parse(nonOptionArgs.subList(1, nonOptionArgs.size()));
        } catch (ArgumentException e) {
            err.println(e.getMessage());
            usage.print(name, command);
            return ExitStatus.ERROR;
        }

        log.info("サブコマンドを開始します{}: {} {}", arguments.dryRun() ? "（dry-run）" : "", name, arguments.asMap());
        long started = System.nanoTime();
        Cancellation cancellation = new Cancellation(Thread.currentThread());
        Thread hook = new Thread(() -> onShutdown(name, cancellation), "cli-shutdown");
        Runtime.getRuntime().addShutdownHook(hook);
        ExitStatus status = ExitStatus.ERROR;
        try {
            try {
                status = run(name, command, arguments, cancellation);
            } catch (Exception e) {
                if (cancellation.isRequested()) {
                    log.warn("サブコマンドが中断で例外を投げました: {}", name, e);
                } else {
                    log.error("サブコマンドが失敗しました: {}", name, e);
                }
                status = ExitStatus.ERROR;
            }
            if (cancellation.isRequested()) {
                log.warn("サブコマンドが中断されました: {}", name);
                status = ExitStatus.ERROR;
            }
            log.info("サブコマンドを終了します: {} {}({}) {}", name, status, status.code(), elapsed(started));
        } finally {
            // Error で抜けたときも、終わったことを知らせてフックを外す（外さないと、JVM の終了時にフックが待ってしまう）
            cancellation.finish(status);
            if (!cancellation.isRequested()) {
                try {
                    Runtime.getRuntime().removeShutdownHook(hook);
                } catch (IllegalStateException e) {
                    // 終わった直後にシャットダウンが始まった。フックが、この終了状態で JVM を止める
                }
            }
        }
        return status;
    }

    /**
     * シャットダウンフック：中断（Ctrl+C・SIGTERM）を受け取ったら、サブコマンドに中断を要求し、終わるのを待ってから
     * JVM を止める。シャットダウンの最中は {@link System#exit} を呼べないので、{@link Runtime#halt} で終了コードを決める。
     *
     * @param name サブコマンド名
     * @param cancellation 中断の要求
     */
    private void onShutdown(String name, Cancellation cancellation) {
        if (!cancellation.request()) {
            // 中断より先にサブコマンドが終わっていた
            ExitStatus status = cancellation.status();
            Runtime.getRuntime().halt(status == null ? ExitStatus.ERROR.code() : status.code());
            return;
        }
        log.warn("中断を受け取りました。サブコマンドが終わるのを待ちます（上限 {}）: {}", gracePeriod, name);
        try {
            if (!cancellation.awaitFinish(gracePeriod)) {
                log.error("サブコマンドが {} 以内に終わらなかったので、打ち切ります: {}", gracePeriod, name);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Runtime.getRuntime().halt(ExitStatus.ERROR.code());
    }

    /**
     * 開始からの経過時間を、秒で小数点以下 3 桁まで書く（例：{@code 1.234s}）。
     *
     * @param started 開始の時刻（{@link System#nanoTime()}）
     * @return 経過時間
     */
    private static String elapsed(long started) {
        return String.format(Locale.ROOT, "%.3fs", (System.nanoTime() - started) / 1_000_000_000.0);
    }

    /**
     * 組み込みの {@code help}：使い方を標準出力に出す。
     *
     * @param targets {@code help} より後ろの引数（なし、またはサブコマンド名 1 つ）
     * @return 使い方を出せたら {@link ExitStatus#NORMAL}、引数の誤りなら {@link ExitStatus#ERROR}
     */
    private ExitStatus help(List<String> targets) {
        if (targets.isEmpty() || (targets.size() == 1 && SubCommandRegistry.HELP.equals(targets.getFirst()))) {
            new UsagePrinter(System.out).printAll(registry.all());
            return ExitStatus.NORMAL;
        }
        if (targets.size() > 1) {
            return usageError("help に指定できるサブコマンドは 1 つです: " + String.join(" ", targets));
        }
        String target = targets.getFirst();
        Optional<SubCommand> found = registry.find(target);
        if (found.isEmpty()) {
            return usageError("不明なサブコマンドです: " + target);
        }
        new UsagePrinter(System.out).print(target, found.get());
        return ExitStatus.NORMAL;
    }

    /**
     * 誤りのメッセージと全体の使い方を標準エラーに出す（サブコマンドがない・不明・{@code help} の誤り）。
     *
     * @param message 誤りのメッセージ
     * @return {@link ExitStatus#ERROR}
     */
    private ExitStatus usageError(String message) {
        PrintStream err = System.err;
        err.println(message);
        new UsagePrinter(err).printAll(registry.all());
        return ExitStatus.ERROR;
    }

    /**
     * 機能ID と実行識別名を束縛して、サブコマンドを実行する。
     *
     * <p>束縛の中でファイル操作の窓口を try-with-resources で開き、
     * それを持つ {@link cherry.cli.core.CommandContext} を組み立てて渡す。窓口はサブコマンドの終了時に閉じる（一時領域も消える）。
     */
    private ExitStatus run(String name, SubCommand command, Arguments arguments, Cancellation cancellation)
            throws Exception {
        ScopedValue.Carrier carrier = ScopedValue.where(ExecutionContext.FUNCTION_ID, name);
        Optional<String> runName = arguments.runName();
        if (runName.isPresent()) {
            carrier = carrier.where(ExecutionContext.RUN_NAME, runName.get());
        }
        return carrier.call(() -> {
            try (FileSpaceManager manager = fileSpaces.openManager()) {
                return command.execute(new DefaultCommandContext(name, arguments, manager, cancellation));
            }
        });
    }
}
