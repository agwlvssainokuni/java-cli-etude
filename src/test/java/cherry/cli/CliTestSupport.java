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

import cherry.cli.core.testing.CliResult;
import cherry.cli.core.testing.CliTester;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;

/**
 * CLI を実際に起動して確かめるテストの共通の部品。
 *
 * <p>アプリケーションの代わりに、自動構成だけを有効にした {@link TestApplication} と、テスト用のサブコマンド
 * （{@link ProbeCommands}）を、仕組みが配るテストの道具（{@code CliTester}）で起動する。
 */
abstract class CliTestSupport {

    /** 基底ディレクトリにする一時ディレクトリ。 */
    @TempDir
    Path baseDir;

    /** ファイル領域の設定（一時ディレクトリを基底ディレクトリにし、count-lines の領域を置く）を付けた道具。 */
    CliTester cli() {
        return cliWithoutFileSpace().baseDirectory(baseDir)
                .property("cli.file-space.spaces.count-lines", "functions/count-lines");
    }

    /** ファイル領域の設定を付けない道具（仕組みには基底ディレクトリの既定値がない）。 */
    static CliTester cliWithoutFileSpace() {
        return CliTester.of(TestApplication.class, ProbeCommands.class);
    }

    /** {@link #cli()} で実行し、その実行の終了コードと出力を取る。 */
    CliResult capture(String... args) {
        return cli().run(args);
    }

    /** {@link #cli()} で実行し、終了コードを返す。 */
    int run(String... args) {
        return capture(args).exitCode();
    }

    static String[] concat(String[] head, String... tail) {
        String[] all = new String[head.length + tail.length];
        System.arraycopy(head, 0, all, 0, head.length);
        System.arraycopy(tail, 0, all, head.length, tail.length);
        return all;
    }
}
