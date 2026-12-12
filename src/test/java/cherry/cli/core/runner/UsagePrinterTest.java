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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.ArgumentSpec;
import cherry.cli.core.argument.ArgumentType;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UsagePrinterTest {

    enum Mode { FULL, DRY_RUN }

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final UsagePrinter printer = new UsagePrinter(new PrintStream(buffer, true, StandardCharsets.UTF_8));

    private String printed() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static SubCommand command(String description, ArgumentSpec spec) {
        return new SubCommand() {
            @Override
            public String description() {
                return description;
            }

            @Override
            public ArgumentSpec argumentSpec() {
                return spec;
            }

            @Override
            public ExitStatus execute(CommandContext context) {
                return ExitStatus.NORMAL;
            }
        };
    }

    /** 引数の行。引数の書き方を 24 文字の幅にそろえる。 */
    private static String argumentLine(String usage, String rest) {
        return "  %-24s %s".formatted(usage, rest);
    }

    @Test
    void printsAllSubcommandsInGivenOrder() {
        Map<String, SubCommand> commands = new LinkedHashMap<>();
        commands.put("alpha", command("最初", ArgumentSpec.none()));
        commands.put("beta", command("", ArgumentSpec.none()));
        printer.printAll(commands);
        assertThat(printed()).isEqualTo(String.join(System.lineSeparator(),
                "使い方: java -jar <jar> [--spring.prop=value ...] <subcommand> [name=value ...]",
                "サブコマンド:",
                "  alpha                最初",
                "  beta                 ",
                "  help                 使い方を出す（help <subcommand> で、サブコマンドの引数）",
                ""));
    }

    @Test
    void printsArgumentsWithFormattedDefaults() {
        ArgumentSpec spec = ArgumentSpec.builder()
                .string("file", "入力")
                .enumeration("mode", Mode.class, Mode.DRY_RUN, "モード")
                .decimal("rate", new BigDecimal("1E+3"), "率")
                .charset("encoding", StandardCharsets.UTF_8, "文字コード")
                .string("output", "出力").optional()
                .build();
        printer.print("sample", command("見本", spec));
        assertThat(printed()).isEqualTo(String.join(System.lineSeparator(),
                "使い方: java -jar <jar> [--spring.prop=value ...] sample [name=value ...]",
                "  見本",
                "引数:",
                argumentLine("file=<文字列>", "（必須）入力"),
                argumentLine("mode=<full|dry-run>", "（省略時: dry-run）モード"),
                argumentLine("rate=<10進数>", "（省略時: 1000）率"),
                argumentLine("encoding=<文字コード>", "（省略時: UTF-8）文字コード"),
                argumentLine("output=<文字列>", "（任意）出力"),
                ""));
    }

    @Test
    void printsNoArgumentsAndOmitsEmptyDescription() {
        printer.print("bare", command("", ArgumentSpec.none()));
        assertThat(printed()).isEqualTo(String.join(System.lineSeparator(),
                "使い方: java -jar <jar> [--spring.prop=value ...] bare [name=value ...]",
                "引数: なし",
                ""));
    }

    @Test
    void masksSensitiveDefaultValue() {
        ArgumentSpec spec = ArgumentSpec.builder().string("token", "abc", "トークン").sensitive().build();
        printer.print("secret", command("", spec));
        assertThat(printed()).contains(argumentLine("token=<文字列>", "（省略時: ***）トークン")).doesNotContain("abc");
    }

    @Test
    void showsConstraints() {
        ArgumentSpec spec = ArgumentSpec.builder()
                .integer("times", 1, "回数").min(1).max(10)
                .string("code", "コード").matches("[A-Z]{3}")
                .build();
        printer.print("limited", command("", spec));
        assertThat(printed()).contains(argumentLine("times=<整数>", "（省略時: 1、1 以上、10 以下）回数"))
                .contains(argumentLine("code=<文字列>", "（必須、形 [A-Z]{3}）コード"));
    }

    @Test
    void showsListArgument() {
        ArgumentSpec spec = ArgumentSpec.builder()
                .list("files", ArgumentType.STRING, List.of("a.txt", "b.txt"), "ファイル").minSize(1)
                .build();
        printer.print("many", command("", spec));
        assertThat(printed()).contains(argumentLine("files=<文字列,...>", "（省略時: a.txt,b.txt、要素 1 個以上）ファイル"));
    }
}
