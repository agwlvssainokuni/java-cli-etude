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

package cherry.cli.command;

import cherry.cli.core.Argument;
import cherry.cli.core.ArgumentSpec;
import cherry.cli.core.ArgumentType;
import cherry.cli.core.Arguments;
import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import org.springframework.stereotype.Component;

/** サブコマンド {@code hello}：挨拶を標準出力に出す（ファイルを扱わない例）。 */
@Component("Hello")
public class Hello implements SubCommand {

    static final Argument<String> NAME = Argument.optional("name", ArgumentType.STRING, "world", "挨拶する相手");
    static final Argument<Integer> TIMES = Argument.optional("times", ArgumentType.INTEGER, 1, "繰り返す回数（1 以上）");

    private static final ArgumentSpec SPEC = ArgumentSpec.of(NAME, TIMES);

    @Override
    public String description() {
        return "挨拶を出す";
    }

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) {
        Arguments args = context.arguments();
        int times = args.get(TIMES);
        if (times < 1) {
            System.err.println("times は 1 以上にしてください: " + times);
            return ExitStatus.ERROR;
        }
        for (int i = 0; i < times; i++) {
            System.out.println("Hello, " + args.get(NAME) + "!");
        }
        return ExitStatus.NORMAL;
    }
}
