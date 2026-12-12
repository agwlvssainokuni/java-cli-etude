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

package cherry.cli.example.command;

import cherry.cli.core.argument.ArgumentSpec;
import cherry.cli.core.argument.Arguments;
import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.filespace.FileSpaceManager;
import cherry.filespace.Space;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * サブコマンド {@code count-lines}：自分の領域のファイルの行数を数える（ファイルを扱う例）。
 *
 * <p>実行識別名（{@code run-name=...}）を指定すれば自分の実行領域、指定しなければ自分の機能ID 領域のファイルを扱う。
 * 行数を標準出力に出し、{@code output} を指定すれば同じ領域のファイルにも書く。行数が 0 なら警告にする。
 */
@Component("CountLines")
public class CountLines implements SubCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .string("file", "入力ファイル（領域からの相対パス）")
            .string("output", "行数を書くファイル（領域からの相対パス。既にあれば上書き）").optional()
            .charset("encoding", StandardCharsets.UTF_8, "入力ファイルの文字コード")
            .runName("実行識別名（指定すると実行領域のファイルを扱う）").optional()
            .dryRun("true なら行数を数えるだけで、output には書かない")
            .build();

    @Override
    public String description() {
        return "ファイルの行数を数える";
    }

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) throws IOException {
        Arguments args = context.arguments();
        Charset charset = args.getCharset("encoding");
        FileSpaceManager manager = context.fileSpaceManager();
        Space own = context.runName().isPresent() ? manager.currentRunSpace() : manager.currentSpace();

        long count;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(manager.newInputStream(own.path(args.getString("file"))), charset))) {
            count = reader.lines().count();
        }
        System.out.println(count);

        Optional<String> output = args.findString("output");
        if (output.isPresent()) {
            if (context.dryRun()) {
                System.out.println("dry-run のため書きません: " + output.get());
            } else {
                manager.write(own.path(output.get()), (count + "\n").getBytes(charset), true);
            }
        }
        return count == 0 ? ExitStatus.WARNING : ExitStatus.NORMAL;
    }
}
