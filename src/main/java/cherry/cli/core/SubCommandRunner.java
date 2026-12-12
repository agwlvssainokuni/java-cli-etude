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

package cherry.cli.core;

import cherry.filespace.ExecutionContext;
import cherry.filespace.FileSpaces;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;

/**
 * コマンドラインで指定されたサブコマンドを実行し、終了コードを保持する。
 *
 * <p>Spring Boot の non-option 引数（{@code --} で始まらない引数）の先頭をサブコマンド名、残りを
 * サブコマンドの引数（{@code name=value}）とする。{@code --aaa.bbb=ccc} の形の引数は Spring Boot のパラメータであり、
 * ここでは扱わない。
 *
 * <p>処理の流れ：
 * <ol>
 *   <li>サブコマンド名（kebab-case）を Bean 名（PascalCase）に変換し、{@link SubCommand} の Bean を取得する
 *   <li>{@link SubCommand#argumentSpec()} で引数を解析・検証する
 *   <li>機能ID（= サブコマンド名）と、指定があれば実行識別名（{@code cli.run-name}）を束縛して実行する
 * </ol>
 * サブコマンド名がない、該当する Bean がない、引数が仕様に合わない場合は、使い方を標準エラーに出して
 * {@link ExitStatus#ERROR} にする。実行中の例外は記録して {@link ExitStatus#ERROR} にする。
 */
@Component
public class SubCommandRunner implements ApplicationRunner, ExitCodeGenerator {

    private static final Logger log = LoggerFactory.getLogger(SubCommandRunner.class);

    private final ListableBeanFactory beanFactory;
    private final ObjectProvider<FileSpaces> fileSpaces;
    private final CliProperties properties;
    private ExitStatus exitStatus = ExitStatus.ERROR;

    /**
     * Runner を作る。
     *
     * @param beanFactory サブコマンドの Bean を探す Bean ファクトリ
     * @param fileSpaces ファイル領域（設定がなければ利用不可）
     * @param properties CLI の設定
     */
    public SubCommandRunner(ListableBeanFactory beanFactory, ObjectProvider<FileSpaces> fileSpaces,
            CliProperties properties) {
        this.beanFactory = beanFactory;
        this.fileSpaces = fileSpaces;
        this.properties = properties;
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
     * 直近の実行の終了状態を返す。
     *
     * @return 終了状態
     */
    public ExitStatus exitStatus() {
        return exitStatus;
    }

    /**
     * サブコマンドを実行する。
     *
     * @param nonOptionArgs Spring Boot の non-option 引数（サブコマンド名と、その引数）
     * @return 終了状態
     */
    ExitStatus execute(List<String> nonOptionArgs) {
        PrintStream err = System.err;
        if (nonOptionArgs.isEmpty()) {
            err.println("サブコマンドを指定してください。");
            printUsage(err);
            return ExitStatus.ERROR;
        }
        String name = nonOptionArgs.get(0);
        Optional<SubCommand> found = resolve(name);
        if (found.isEmpty()) {
            err.println("不明なサブコマンドです: " + name);
            printUsage(err);
            return ExitStatus.ERROR;
        }
        SubCommand command = found.get();

        Arguments arguments;
        try {
            arguments = command.argumentSpec().parse(nonOptionArgs.subList(1, nonOptionArgs.size()));
        } catch (ArgumentException e) {
            err.println(e.getMessage());
            printUsage(err, name, command);
            return ExitStatus.ERROR;
        }

        log.info("サブコマンドを開始します: {} {}", name, arguments.asMap());
        ExitStatus status;
        try {
            status = run(name, command, arguments);
        } catch (Exception e) {
            log.error("サブコマンドが失敗しました: {}", name, e);
            status = ExitStatus.ERROR;
        }
        log.info("サブコマンドを終了します: {} {}({})", name, status, status.code());
        return status;
    }

    /** 機能ID と実行識別名を束縛して、サブコマンドを実行する。ファイル操作の窓口は束縛の中で閉じる。 */
    private ExitStatus run(String name, SubCommand command, Arguments arguments) throws Exception {
        ScopedValue.Carrier carrier = ScopedValue.where(ExecutionContext.FUNCTION_ID, name);
        String runName = properties.runName();
        if (runName != null) {
            carrier = carrier.where(ExecutionContext.RUN_NAME, runName);
        }
        return carrier.call(() -> {
            try (DefaultCommandContext context = new DefaultCommandContext(name, arguments, fileSpaces)) {
                return command.execute(context);
            }
        });
    }

    /** サブコマンド名に該当する {@link SubCommand} の Bean を取得する。 */
    private Optional<SubCommand> resolve(String name) {
        return SubCommandNames.toBeanName(name)
                .filter(bean -> beanFactory.containsBean(bean) && beanFactory.isTypeMatch(bean, SubCommand.class))
                .map(bean -> beanFactory.getBean(bean, SubCommand.class));
    }

    /** 全体の使い方と、サブコマンドの一覧を出す。 */
    private void printUsage(PrintStream out) {
        out.println("使い方: java -jar <jar> [--spring.prop=value ...] <subcommand> [name=value ...]");
        out.println("サブコマンド:");
        Map<String, SubCommand> commands = new TreeMap<>();
        for (String bean : beanFactory.getBeanNamesForType(SubCommand.class)) {
            SubCommandNames.toSubcommand(bean)
                    .ifPresent(sub -> commands.put(sub, beanFactory.getBean(bean, SubCommand.class)));
        }
        commands.forEach((sub, command) -> out.printf("  %-20s %s%n", sub, command.description()));
    }

    /** サブコマンドの使い方と、引数の一覧を出す。 */
    private static void printUsage(PrintStream out, String name, SubCommand command) {
        out.println("使い方: java -jar <jar> [--spring.prop=value ...] " + name + " [name=value ...]");
        if (!command.description().isEmpty()) {
            out.println("  " + command.description());
        }
        List<Argument<?>> arguments = command.argumentSpec().arguments();
        if (arguments.isEmpty()) {
            out.println("引数: なし");
            return;
        }
        out.println("引数:");
        for (Argument<?> argument : arguments) {
            Object defaultValue = argument.defaultValue();
            String note = argument.required() ? "必須" : defaultValue != null ? "省略時: " + defaultValue : "任意";
            out.printf("  %-24s （%s）%s%n", argument.name() + "=<" + argument.type().displayName() + ">", note,
                    argument.description());
        }
    }
}
