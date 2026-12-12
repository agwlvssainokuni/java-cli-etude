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

import java.util.Map;
import org.springframework.boot.SpringApplication;

/**
 * CLI のアプリケーションを起動し、終了コードを返す。アプリケーションの {@code main} から呼ぶ。
 *
 * <pre>{@code
 * @SpringBootApplication
 * public class MyApplication {
 *     public static void main(String[] args) {
 *         System.exit(CliLauncher.run(MyApplication.class, args));
 *     }
 * }
 * }</pre>
 *
 * <p>コマンドラインは次の形で指定する。
 * <pre>
 * java -jar &lt;jar&gt; [--spring.prop=value ...] &lt;subcommand&gt; [name=value ...]
 * </pre>
 * {@code --} で始まる引数は Spring Boot のパラメータ（{@code Environment} のプロパティ）として扱い、
 * それ以外の引数（Spring Boot の non-option 引数）を、先頭がサブコマンド名、残りがサブコマンドの引数として扱う。
 *
 * <p>サブコマンドの実行は仕組み（自動構成が登録する Runner）が行い、終了コード（{@link ExitStatus}）は
 * {@link SpringApplication#exit} を通して返す。コンテキストの起動自体に失敗した場合（設定の誤りなど）は
 * {@link ExitStatus#ERROR} の終了コードを返す。
 *
 * <p>中断（Ctrl+C・SIGTERM）は仕組みが扱うので、Spring のシャットダウンフックは登録しない。
 */
public final class CliLauncher {

    private CliLauncher() {
    }

    /**
     * CLI を実行し、終了コードを返す（JVM は終了しない）。
     *
     * @param source アプリケーションの構成クラス（{@code @SpringBootApplication} を付けたクラス）
     * @param args コマンドライン引数
     * @return 終了コード
     */
    public static int run(Class<?> source, String... args) {
        return run(new Class<?>[] {source}, args);
    }

    /**
     * 構成クラスを複数指定して CLI を実行し、終了コードを返す（JVM は終了しない）。
     *
     * @param sources アプリケーションの構成クラス
     * @param args コマンドライン引数
     * @return 終了コード
     */
    public static int run(Class<?>[] sources, String... args) {
        try {
            SpringApplication application = new SpringApplication(sources);
            // 中断（Ctrl+C・SIGTERM）は仕組みの Runner が扱う。Spring の終了の処理（コンテキストやログを閉じる）が
            // 実行中のサブコマンドと並行に走らないよう、Spring のシャットダウンフックは登録しない
            application.setRegisterShutdownHook(false);
            // ログを止めるシャットダウンの処理も登録しない（中断のログを最後まで出すため）。利用側の設定で上書きできる
            application.setDefaultProperties(Map.of("logging.register-shutdown-hook", "false"));
            return SpringApplication.exit(application.run(args));
        } catch (RuntimeException e) {
            // 起動の失敗は Spring Boot が記録する（FailureAnalyzer の報告を含む）
            return ExitStatus.ERROR.code();
        }
    }
}
