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

import cherry.cli.core.ExitStatus;
import cherry.cli.core.runner.SubCommandRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * CLI の起動クラス。
 *
 * <p>コマンドラインは次の形で指定する。
 * <pre>
 * java -jar java-cli-etude.jar [--spring.prop=value ...] &lt;subcommand&gt; [name=value ...]
 * </pre>
 * {@code --} で始まる引数は Spring Boot のパラメータ（{@code Environment} のプロパティ）として扱い、
 * それ以外の引数（Spring Boot の non-option 引数）を、先頭がサブコマンド名、残りがサブコマンドの引数として扱う。
 *
 * <p>サブコマンドの実行は {@link SubCommandRunner} が行い、終了コード（{@link ExitStatus}）は
 * {@link SpringApplication#exit} を通して JVM の終了コードにする。コンテキストの起動自体に失敗した場合
 * （設定の誤りなど）は {@link ExitStatus#ERROR} で終了する。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CliApplication {

    /**
     * CLI を実行し、終了コードで JVM を終了する。
     *
     * @param args コマンドライン引数
     */
    public static void main(String[] args) {
        System.exit(run(args));
    }

    /**
     * CLI を実行し、終了コードを返す（JVM は終了しない）。
     *
     * @param args コマンドライン引数
     * @return 終了コード
     */
    static int run(String... args) {
        return run(new Class<?>[] {CliApplication.class}, args);
    }

    /**
     * 指定した構成で CLI を実行し、終了コードを返す（JVM は終了しない）。テストで構成を足すために使う。
     *
     * @param sources Spring の構成クラス
     * @param args コマンドライン引数
     * @return 終了コード
     */
    static int run(Class<?>[] sources, String... args) {
        try {
            return SpringApplication.exit(SpringApplication.run(sources, args));
        } catch (RuntimeException e) {
            // 起動の失敗は Spring Boot が記録する（FailureAnalyzer の報告を含む）
            return ExitStatus.ERROR.code();
        }
    }
}
