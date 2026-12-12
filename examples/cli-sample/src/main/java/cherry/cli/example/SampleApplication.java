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

package cherry.cli.example;

import cherry.cli.core.CliLauncher;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 事例のアプリケーションの起動クラス。
 *
 * <p>このパッケージとサブパッケージ（{@code cherry.cli.example.command}）のサブコマンドをコンポーネントスキャンで登録する。
 * サブコマンドを実行する仕組みの Bean は、仕組みの自動構成が登録する。
 *
 * <pre>
 * java -jar cli-sample.jar [--spring.prop=value ...] &lt;subcommand&gt; [name=value ...]
 * </pre>
 */
@SpringBootApplication
public class SampleApplication {

    /**
     * CLI を実行し、終了コードで JVM を終了する。
     *
     * @param args コマンドライン引数
     */
    public static void main(String[] args) {
        System.exit(CliLauncher.run(SampleApplication.class, args));
    }
}
