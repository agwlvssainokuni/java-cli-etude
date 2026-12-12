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

import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.ArgumentSpec;
import cherry.cli.core.argument.ArgumentType;
import cherry.cli.core.argument.Arguments;
import cherry.filespace.ExecutionContext;
import cherry.filespace.FileSpaceManager;
import cherry.filespace.Space;
import cherry.filespace.SpacePath;
import cherry.filespace.TempSpace;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;

/** テスト用のサブコマンド。コンポーネントスキャンの対象にしないよう、注釈を付けずに構成として渡す。 */
class ProbeCommands {

    static final List<String> bound = new ArrayList<>();

    /** {@code temp} が、実行中に一時領域のルートの中身を数える場所（null なら数えない）。 */
    static @Nullable Path observedTempRoot;

    /** 挨拶を出す（事例の hello と同じ形）。times が 1 未満なら ERROR を返す。 */
    @Bean("Hello")
    SubCommand hello() {
        return new SubCommand() {
            @Override
            public String description() {
                return "挨拶を出す";
            }

            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder()
                        .string("name", "world", "挨拶する相手")
                        .integer("times", 1, "繰り返す回数（1 以上）")
                        .build();
            }

            @Override
            public ExitStatus execute(CommandContext context) {
                Arguments args = context.arguments();
                int times = args.getInteger("times");
                if (times < 1) {
                    System.err.println("times は 1 以上にしてください: " + times);
                    return ExitStatus.ERROR;
                }
                for (int i = 0; i < times; i++) {
                    System.out.println("Hello, " + args.getString("name") + "!");
                }
                return ExitStatus.NORMAL;
            }
        };
    }

    /** ファイルの行数を数える（事例の count-lines と同じ形）。0 行なら WARNING を返す。 */
    @Bean("CountLines")
    SubCommand countLines() {
        return new SubCommand() {
            @Override
            public String description() {
                return "ファイルの行数を数える";
            }

            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder()
                        .string("file", "入力ファイル（領域からの相対パス）")
                        .string("output", "行数を書くファイル（領域からの相対パス）").optional()
                        .charset("encoding", StandardCharsets.UTF_8, "文字コード")
                        .runName("実行識別名").optional()
                        .dryRun("true なら output に書かない")
                        .build();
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
                if (!context.dryRun()) {
                    args.findString("output")
                            .ifPresent(output -> manager.write(own.path(output), (count + "\n").getBytes(charset), true));
                }
                return count == 0 ? ExitStatus.WARNING : ExitStatus.NORMAL;
            }
        };
    }

    @Bean("Warn")
    SubCommand warn() {
        return new SubCommand() {
            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder().runName("実行識別名").optional().build();
            }

            @Override
            public ExitStatus execute(CommandContext context) {
                bound.add(context.name());
                bound.add(ExecutionContext.FUNCTION_ID.get());
                bound.add(ExecutionContext.RUN_NAME.isBound() ? ExecutionContext.RUN_NAME.get() : "-");
                bound.add(context.runName().orElse("-"));
                return ExitStatus.WARNING;
            }
        };
    }

    @Bean("FailHard")
    SubCommand failHard() {
        // argumentSpec() は既定（引数なし）のまま
        return _ -> {
            throw new IllegalStateException("boom");
        };
    }

    /** 一時領域にファイルを書き、書けたことを記録する。fail=true なら、そのあとで例外を投げる。 */
    @Bean("Temp")
    SubCommand temp() {
        return new SubCommand() {
            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder().bool("fail", false, "書いたあとで例外を投げる").build();
            }

            @Override
            public ExitStatus execute(CommandContext context) throws IOException {
                FileSpaceManager manager = context.fileSpaceManager();
                TempSpace temp = manager.createTempSpace();
                manager.write(temp.path("work.txt"), "x".getBytes(StandardCharsets.UTF_8), false);
                bound.add("written:" + manager.listFiles(temp.rootPath()).size());
                Path root = observedTempRoot;
                if (root != null) {
                    try (Stream<Path> children = Files.list(root)) {
                        bound.add("onDisk:" + children.count());
                    }
                }
                if (context.arguments().getBoolean("fail")) {
                    throw new IllegalStateException("一時領域に書いたあとの失敗");
                }
                return ExitStatus.NORMAL;
            }
        };
    }

    /** 共用領域 exchange にファイルを書き、それを機能ID other の領域へ copy する。 */
    @Bean("Share")
    SubCommand share() {
        return context -> {
            FileSpaceManager manager = context.fileSpaceManager();
            SpacePath shared = manager.sharedSpace("exchange").path("a.txt");
            manager.write(shared, "shared".getBytes(StandardCharsets.UTF_8), true);
            manager.copy(shared, manager.space("other").path("a.txt"));
            return ExitStatus.NORMAL;
        };
    }

    @Bean("NotCommand")
    String notCommand() {
        return "x";
    }

    /** Error（Exception でない Throwable）を投げる。 */
    @Bean("ThrowError")
    SubCommand throwError() {
        return _ -> {
            throw new AssertionError("致命的な誤り");
        };
    }

    /** 引数の型の変換の関数が null を返す（プログラムの誤り）。 */
    @Bean("NullType")
    SubCommand nullType() {
        return new SubCommand() {
            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder().argument("v", ArgumentType.of("壊れた型", _ -> null), "値").build();
            }

            @Override
            public ExitStatus execute(CommandContext context) {
                return ExitStatus.NORMAL;
            }
        };
    }

    /** 秘密の値（token）を受け取る。 */
    @Bean("Secret")
    SubCommand secret() {
        return new SubCommand() {
            @Override
            public ArgumentSpec argumentSpec() {
                return ArgumentSpec.builder().string("user", "利用者").string("token", "トークン").sensitive().build();
            }

            @Override
            public ExitStatus execute(CommandContext context) {
                bound.add(context.arguments().getString("token"));
                return ExitStatus.NORMAL;
            }
        };
    }

    /** 実行中の中断の要求（{@code CommandContext#isCancelled()}）を記録する。 */
    @Bean("Cancellation")
    SubCommand cancellation() {
        return context -> {
            bound.add("cancelled:" + context.isCancelled());
            return ExitStatus.NORMAL;
        };
    }

    /** 予約した名前 help に当たる Bean。組み込みの help が優先し、呼ばれない。 */
    @Bean("Help")
    SubCommand userHelp() {
        return _ -> {
            System.out.println("利用者の help");
            return ExitStatus.WARNING;
        };
    }

    /** SubCommand だが、Bean 名が PascalCase でない（サブコマンド名に変換できない）。 */
    @Bean("badName")
    SubCommand badName() {
        return _ -> ExitStatus.NORMAL;
    }
}
