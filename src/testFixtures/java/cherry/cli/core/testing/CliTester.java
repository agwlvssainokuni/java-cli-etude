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

package cherry.cli.core.testing;

import cherry.cli.core.CliLauncher;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * CLI のアプリケーションを {@link CliLauncher} で実際に起動し、終了コードと出力を取るテストの道具。
 *
 * <p>アプリケーションのテストで、次のように使う（{@code testImplementation(testFixtures("cherry.cli:java-cli-etude"))}）。
 * <pre>{@code
 * @TempDir Path baseDir;
 *
 * @Test
 * void greets() {
 *     CliResult result = CliTester.of(MyApplication.class).baseDirectory(baseDir).run("hello", "name=CLI");
 *     assertThat(result.exitCode()).isZero();
 *     assertThat(result.out()).contains("Hello, CLI!");
 * }
 * }</pre>
 *
 * <p>実行のあいだ、{@link System#out} と {@link System#err} を差し替えて出力を取る（取った出力は、元の出力先にも出す）。
 * 差し替えは JVM 全体に効くので、同時に 1 つの実行だけを行う（並行して呼ぶと、順に実行する）。
 * インスタンスは変更できず、{@link #property}・{@link #baseDirectory} は設定を加えた新しいインスタンスを返す。
 */
public final class CliTester {

    private final Class<?>[] sources;
    private final List<String> properties;

    private CliTester(Class<?>[] sources, List<String> properties) {
        this.sources = sources.clone();
        this.properties = List.copyOf(properties);
    }

    /**
     * 起動するアプリケーションを指定する。
     *
     * @param sources アプリケーションの構成クラス（{@code @SpringBootApplication} を付けたクラスなど）
     * @return 道具
     * @throws IllegalArgumentException 構成クラスを指定しない場合
     */
    public static CliTester of(Class<?>... sources) {
        if (sources.length == 0) {
            throw new IllegalArgumentException("構成クラスを 1 つ以上指定してください");
        }
        return new CliTester(sources, List.of());
    }

    /**
     * Spring Boot のパラメータ（{@code --name=value}）を加える。実行のたびに、サブコマンドの前に渡す。
     *
     * @param name プロパティ名（例：{@code cli.file-space.spaces.count-lines}）
     * @param value 値
     * @return パラメータを加えた道具
     */
    public CliTester property(String name, String value) {
        List<String> added = new ArrayList<>(properties);
        added.add("--" + name + "=" + value);
        return new CliTester(sources, added);
    }

    /**
     * ファイル領域の基底ディレクトリ（{@code cli.file-space.base-directory}）を指定する。テストでは一時ディレクトリを渡す。
     *
     * @param directory 基底ディレクトリ（あらかじめ作っておく）
     * @return 基底ディレクトリを指定した道具
     */
    public CliTester baseDirectory(Path directory) {
        return property("cli.file-space.base-directory", directory.toString());
    }

    /**
     * CLI を実行し、終了コードと、その実行で出た標準出力・標準エラーを返す。
     *
     * @param args コマンドライン引数（サブコマンド名と {@code name=value}。{@code --name=value} も混ぜてよい）
     * @return 実行の結果
     */
    public CliResult run(String... args) {
        String[] all = new String[properties.size() + args.length];
        for (int i = 0; i < properties.size(); i++) {
            all[i] = properties.get(i);
        }
        System.arraycopy(args, 0, all, properties.size(), args.length);
        synchronized (CliTester.class) {
            PrintStream originalOut = System.out;
            PrintStream originalErr = System.err;
            Charset outCharset = originalOut.charset();
            Charset errCharset = originalErr.charset();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ByteArrayOutputStream err = new ByteArrayOutputStream();
            System.setOut(new PrintStream(new Tee(originalOut, out), true, outCharset));
            System.setErr(new PrintStream(new Tee(originalErr, err), true, errCharset));
            int exitCode;
            try {
                exitCode = CliLauncher.run(sources, all);
            } finally {
                System.out.flush();
                System.err.flush();
                System.setOut(originalOut);
                System.setErr(originalErr);
            }
            return new CliResult(exitCode, out.toString(outCharset), err.toString(errCharset));
        }
    }

    /** 書いたバイトを、元の出力先と、取るための出力先の両方に書く。 */
    private static final class Tee extends OutputStream {

        private final OutputStream original;
        private final OutputStream captured;

        Tee(OutputStream original, OutputStream captured) {
            this.original = original;
            this.captured = captured;
        }

        @Override
        public void write(int b) throws IOException {
            original.write(b);
            captured.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            original.write(b, off, len);
            captured.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            original.flush();
            captured.flush();
        }
    }
}
