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
import cherry.cli.core.CommandContext;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import cherry.cli.core.argument.ArgumentSpec;
import cherry.cli.core.argument.ArgumentType;
import cherry.cli.core.argument.Arguments;
import cherry.cli.core.testing.CliResult;
import cherry.cli.core.testing.CliTester;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * コマンドラインから終了コードまでを、{@link CliLauncher} で実際に Spring Boot を起動して確かめる。
 *
 * <p>アプリケーションの代わりに、自動構成だけを有効にした {@link TestApplication} と、テスト用のサブコマンド
 * （{@link ProbeCommands}）を使う。仕組みの Bean は、利用側と同じく自動構成で登録される。
 */
class CliLauncherTest {

    /** テスト用のアプリケーション。コンポーネントスキャンはせず、自動構成だけを有効にする。 */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {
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

    @TempDir
    Path baseDir;

    /** テスト用のサブコマンド。コンポーネントスキャンの対象にしないよう、注釈を付けずに構成として渡す。 */
    static class ProbeCommands {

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

    /** ファイル領域の設定（一時ディレクトリを基底ディレクトリにし、count-lines の領域を置く）を付けた道具。 */
    private CliTester cli() {
        return cliWithoutFileSpace().baseDirectory(baseDir)
                .property("cli.file-space.spaces.count-lines", "functions/count-lines");
    }

    /** ファイル領域の設定を付けない道具（仕組みには基底ディレクトリの既定値がない）。 */
    private static CliTester cliWithoutFileSpace() {
        return CliTester.of(TestApplication.class, ProbeCommands.class);
    }

    /** {@link #cli()} で実行し、その実行の終了コードと出力を取る。 */
    private CliResult capture(String... args) {
        return cli().run(args);
    }

    /** {@link #cli()} で実行し、終了コードを返す。 */
    private int run(String... args) {
        return capture(args).exitCode();
    }

    /** {@link #cliWithoutFileSpace()} で実行し、その実行の終了コードと出力を取る。 */
    private static CliResult captureWithoutFileSpace(String... args) {
        return cliWithoutFileSpace().run(args);
    }

    @Test
    void runsSubcommandWithArguments() {
        CliResult result = capture("hello", "name=CLI");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("Hello, CLI!");
    }

    @Test
    void logsStartWithArgumentsAndEndWithStatus() {
        // 開始のログには、指定した引数と省略時の値を、終了のログには、終了状態と終了コードを出す
        CliResult normal = capture("hello", "name=CLI");
        assertThat(normal.out()).contains("サブコマンドを開始します: hello {name=CLI, times=1}")
                .containsPattern("サブコマンドを終了します: hello NORMAL\\(0\\) \\d+\\.\\d{3}s");

        CliResult warning = capture("warn", "run-name=run-1");
        assertThat(warning.out()).contains("サブコマンドを開始します: warn {run-name=run-1}")
                .contains("サブコマンドを終了します: warn WARNING(4)");

        CliResult error = capture("fail-hard");
        assertThat(error.out()).contains("サブコマンドを開始します: fail-hard {}")
                .contains("サブコマンドが失敗しました: fail-hard")
                .contains("サブコマンドを終了します: fail-hard ERROR(8)");

        // 引数の誤りでは、サブコマンドを開始しない
        CliResult invalid = capture("hello", "nme=x");
        assertThat(invalid.out()).doesNotContain("サブコマンドを開始します");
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

    /** 一時領域のルート（既定のサブパス temp）の中にある、払い出された一時領域。 */
    private List<Path> tempSpaces() throws IOException {
        try (Stream<Path> children = Files.list(baseDir.resolve("temp"))) {
            return children.toList();
        }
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
    void separatesSpringParametersFromSubcommandArguments() {
        CliResult result = capture("--logging.level.cherry.cli=warn", "hello", "--spring.main.lazy-initialization=true",
                "name=x");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("Hello, x!");
    }

    @Test
    void returnsWarningAndBindsFunctionIdAndRunName() {
        ProbeCommands.bound.clear();
        assertThat(run("warn", "run-name=run-1")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "run-1", "run-1");

        ProbeCommands.bound.clear();
        assertThat(run("warn")).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "-", "-");
    }

    @Test
    void rejectsRunNameNotAcceptedOrInvalid() {
        CliResult notAccepted = capture("hello", "run-name=run-1");
        assertThat(notAccepted.exitCode()).isEqualTo(8);
        assertThat(notAccepted.err()).contains("未定義の引数です: run-name");

        CliResult slash = capture("warn", "run-name=a/b");
        assertThat(slash.exitCode()).isEqualTo(8);
        assertThat(slash.err()).contains("引数 run-name の値を 実行識別名 として解釈できません: a/b")
                .contains("run-name=<実行識別名>");

        CliResult empty = capture("warn", "run-name=");
        assertThat(empty.exitCode()).isEqualTo(8);
        assertThat(empty.err()).contains("引数 run-name の値を 実行識別名 として解釈できません: " + System.lineSeparator())
                .contains("run-name=<実行識別名>");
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
    void returnsErrorOnException() {
        CliResult result = capture("fail-hard");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("boom");
    }

    @Test
    void rejectsArgumentsByDefault() {
        CliResult result = capture("fail-hard", "x=1");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("未定義の引数です: x").contains("引数: なし");
    }

    @Test
    void returnsErrorWithUsage() {
        CliResult none = capture();
        assertThat(none.exitCode()).isEqualTo(8);
        assertThat(none.err()).contains("サブコマンドを指定してください").contains("count-lines").contains("fail-hard")
                .doesNotContain("not-command");

        for (String name : List.of("no-such", "Hello", "not-command")) {
            CliResult unknown = capture(name);
            assertThat(unknown.exitCode()).as(name).isEqualTo(8);
            assertThat(unknown.err()).as(name).contains("不明なサブコマンドです: " + name).contains("count-lines")
                    .doesNotContain("Hello, world!");
        }
    }

    @Test
    void runsSubcommandWithTypedArguments() {
        CliResult result = capture("hello", "name=T", "times=2");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).containsSubsequence("Hello, T!", "Hello, T!");
    }

    @Test
    void returnsErrorOnInvalidArguments() {
        CliResult unknown = capture("hello", "nme=x");
        assertThat(unknown.exitCode()).isEqualTo(8);
        assertThat(unknown.err()).contains("未定義の引数です: nme").contains("name=<文字列>").contains("times=<整数>");
        CliResult unconvertible = capture("hello", "times=two");
        assertThat(unconvertible.exitCode()).isEqualTo(8);
        assertThat(unconvertible.err()).contains("引数 times の値を 整数 として解釈できません: two");
        CliResult missing = capture("count-lines");
        assertThat(missing.exitCode()).isEqualTo(8);
        assertThat(missing.err()).contains("必須の引数がありません: file");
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

    /** 共用領域 exchange（share が使える）と、機能ID share・other の領域を置く設定。 */
    private static String[] sharedSpaceConfig(String functionId, String... more) {
        return concat(new String[] {
            "--cli.file-space.spaces.share=functions/share",
            "--cli.file-space.spaces.other=functions/other",
            "--cli.file-space.shared-spaces.exchange.sub-path=shared/exchange",
            "--cli.file-space.shared-spaces.exchange.function-ids[0]=" + functionId,
        }, more);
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

    @Test
    void returnsErrorOnErrorThrown() {
        CliResult result = capture("throw-error");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("致命的な誤り");
    }

    @Test
    void excludesSubCommandBeanWithNonPascalCaseName() {
        // Bean 名 badName はサブコマンド名に変換できないので、一覧に出ない
        CliResult none = capture();
        assertThat(none.exitCode()).isEqualTo(8);
        assertThat(none.err()).contains("count-lines").doesNotContain("bad").doesNotContain("Bad");

        // bad-name の Bean 名は BadName なので、badName には届かない
        for (String name : List.of("bad-name", "badName", "badname")) {
            CliResult unknown = capture(name);
            assertThat(unknown.exitCode()).as(name).isEqualTo(8);
            assertThat(unknown.err()).as(name).contains("不明なサブコマンドです: " + name);
        }
    }

    @Test
    void helloReturnsErrorOnNonPositiveTimes() {
        CliResult result = capture("hello", "times=0");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("times は 1 以上にしてください: 0");
        assertThat(result.out()).doesNotContain("Hello,").contains("サブコマンドを終了します: hello ERROR(8)");
    }

    /** ファイル領域の設定（一時ディレクトリを基底ディレクトリにする）を付けた引数。 */
    private String[] withBaseDirectory(String... args) {
        return concat(new String[] {"--cli.file-space.base-directory=" + baseDir}, args);
    }

    @Test
    void runsWithSingleApplicationClass() {
        // CliTester は構成クラスの配列の形で起動するので、1 クラス版は CliLauncher を直接呼ぶ（出力の代わりに記録で確かめる）
        ProbeCommands.bound.clear();
        assertThat(CliLauncher.run(ProbeApplication.class, withBaseDirectory("warn"))).isEqualTo(4);
        assertThat(ProbeCommands.bound).containsExactly("warn", "warn", "-", "-");
    }

    @Test
    void failsToStartWhenOnlyBaseDirectoryIsOmitted() {
        // ファイル領域の設定はあるが、基底ディレクトリだけを書き忘れた
        CliResult result = captureWithoutFileSpace("--cli.file-space.spaces.count-lines=functions/count-lines", "hello");
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.all()).contains("ファイル領域が設定されていません").doesNotContain("Hello, world!");
    }

    @Test
    void runsOnceEvenWhenCorePackagesAreScanned() {
        CliResult result = CliTester.of(ScanningApplication.class).baseDirectory(baseDir).run("hello", "name=scan");
        assertThat(result.exitCode()).isZero();
        // 自動構成のクラスはコンポーネントスキャンから外れるので、Runner は 1 つだけで、サブコマンドは 1 回だけ動く
        assertThat(result.out().lines().filter("Hello, scan!"::equals)).hasSize(1);
        assertThat(result.out().lines().filter(line -> line.contains("サブコマンドを開始します: hello"))).hasSize(1);
    }

    @Test
    void returnsErrorWithoutUsageWhenConverterReturnsNull() {
        CliResult result = capture("null-type", "v=x");
        assertThat(result.exitCode()).isEqualTo(8);
        // プログラムの誤りなので、利用者向けの「解釈できません」と使い方は出さず、異常終了として記録する
        assertThat(result.all()).contains("型 壊れた型 の変換の関数が null を返しました");
        assertThat(result.err()).doesNotContain("解釈できません").doesNotContain("使い方:");
        assertThat(result.out()).doesNotContain("サブコマンドを開始します: null-type");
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
    void helpPrintsUsageToStandardOutput() {
        // help：全体の使い方を標準出力に出して 0。開始のログは出さない
        CliResult all = capture("help");
        assertThat(all.exitCode()).isZero();
        assertThat(all.out()).contains("サブコマンド:").contains("count-lines").containsPattern("help +使い方を出す")
                .doesNotContain("サブコマンドを開始します");
        assertThat(all.err()).doesNotContain("使い方:");

        // help <subcommand>：そのサブコマンドの使い方を標準出力に出して 0
        CliResult one = capture("help", "hello");
        assertThat(one.exitCode()).isZero();
        assertThat(one.out()).contains("使い方: java -jar <jar> [--spring.prop=value ...] hello [name=value ...]")
                .contains("name=<文字列>").contains("（省略時: world）").doesNotContain("Hello, world!");
    }

    @Test
    void helpRejectsUnknownOrTooManySubcommands() {
        CliResult unknown = capture("help", "no-such");
        assertThat(unknown.exitCode()).isEqualTo(8);
        assertThat(unknown.err()).contains("不明なサブコマンドです: no-such").contains("サブコマンド:");

        CliResult tooMany = capture("help", "hello", "count-lines");
        assertThat(tooMany.exitCode()).isEqualTo(8);
        assertThat(tooMany.err()).contains("help に指定できるサブコマンドは 1 つです: hello count-lines");
    }

    @Test
    void helpIsReservedForBuiltIn() {
        // Bean 名 Help のサブコマンドがあっても、組み込みの help が動き、一覧にも二重に出ない
        CliResult result = capture("help");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).doesNotContain("利用者の help");
        assertThat(result.out().lines().filter(line -> line.startsWith("  help "))).hasSize(1);

        CliResult helpHelp = capture("help", "help");
        assertThat(helpHelp.exitCode()).isZero();
        assertThat(helpHelp.out()).contains("サブコマンド:").doesNotContain("利用者の help");
    }

    @Test
    void masksSensitiveArgumentsInLogs() {
        ProbeCommands.bound.clear();
        CliResult result = capture("secret", "user=u", "token=t0k3n");
        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("サブコマンドを開始します: secret {user=u, token=***}");
        assertThat(result.all()).doesNotContain("t0k3n");
        // サブコマンドは、指定した値を受け取る
        assertThat(ProbeCommands.bound).containsExactly("t0k3n");
    }

    @Test
    void dryRunIsPassedToSubcommandAndLogged() throws IOException {
        Path own = Files.createDirectories(baseDir.resolve("functions/count-lines"));
        Files.writeString(own.resolve("in.txt"), "a\nb\n");

        CliResult dryRun = capture("count-lines", "file=in.txt", "output=out.txt", "dry-run=true");
        assertThat(dryRun.exitCode()).isZero();
        assertThat(dryRun.out()).contains("サブコマンドを開始します（dry-run）: count-lines {file=in.txt, output=out.txt, dry-run=true, encoding=UTF-8}");
        assertThat(own.resolve("out.txt")).doesNotExist();

        // 省略すれば false で、書き込む
        CliResult normal = capture("count-lines", "file=in.txt", "output=out.txt");
        assertThat(normal.out()).contains("サブコマンドを開始します: count-lines {file=in.txt, output=out.txt, encoding=UTF-8, dry-run=false}");
        assertThat(own.resolve("out.txt")).hasContent("2");

        // 宣言していないサブコマンドは受け取らない
        CliResult undeclared = capture("hello", "dry-run=true");
        assertThat(undeclared.exitCode()).isEqualTo(8);
        assertThat(undeclared.err()).contains("未定義の引数です: dry-run");
    }

    private static String[] concat(String[] head, String... tail) {
        String[] all = new String[head.length + tail.length];
        System.arraycopy(head, 0, all, 0, head.length);
        System.arraycopy(tail, 0, all, head.length, tail.length);
        return all;
    }
}
