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

import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.Argument;
import cherry.cli.core.argument.ArgumentConstraint;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

/** 使い方を出力する。出力先は作るときに渡す（仕組みは標準エラーを渡す）。 */
final class UsagePrinter {

    private final PrintStream out;

    /**
     * 使い方の出力を作る。
     *
     * @param out 出力先
     */
    UsagePrinter(PrintStream out) {
        this.out = out;
    }

    /**
     * 全体の使い方と、サブコマンドの一覧を出す。一覧の最後に、組み込みの {@code help} を出す。
     *
     * @param commands サブコマンド名からサブコマンドへの対応（この順に出す）
     */
    void printAll(Map<String, SubCommand> commands) {
        out.println("使い方: java -jar <jar> [--spring.prop=value ...] <subcommand> [name=value ...]");
        out.println("サブコマンド:");
        commands.forEach((sub, command) -> out.printf("  %-20s %s%n", sub, command.description()));
        out.printf("  %-20s %s%n", SubCommandRegistry.HELP, "使い方を出す（help <subcommand> で、サブコマンドの引数）");
    }

    /**
     * サブコマンドの使い方（説明と引数）を出す。省略時の値は、コマンドラインでの書き方で出す。
     *
     * @param name サブコマンド名
     * @param command サブコマンド
     */
    void print(String name, SubCommand command) {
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
            String note = argument.required() ? "必須"
                    : argument.displayedDefaultValue().map(value -> "省略時: " + value).orElse("任意");
            for (ArgumentConstraint<?> constraint : argument.constraints()) {
                note += "、" + constraint.description();
            }
            out.printf("  %-24s （%s）%s%n", argument.name() + "=<" + argument.type().displayName() + ">", note,
                    argument.description());
        }
    }
}
