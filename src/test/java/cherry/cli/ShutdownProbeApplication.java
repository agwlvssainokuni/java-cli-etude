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

import cherry.cli.core.CliLauncher;
import cherry.cli.core.ExitStatus;
import cherry.cli.core.SubCommand;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * {@link ShutdownTest} が別の JVM で起動するアプリケーション。中断（SIGTERM）を受け取るサブコマンドを持つ。
 */
@SpringBootConfiguration
@EnableAutoConfiguration
public class ShutdownProbeApplication {

    /**
     * CLI を実行し、終了コードで JVM を終了する。
     *
     * @param args コマンドライン引数
     */
    public static void main(String[] args) {
        System.exit(CliLauncher.run(ShutdownProbeApplication.class, args));
    }

    /** 中断を要求されるまで待ち、要求されたら後始末をして（正常の終了状態で）戻る。 */
    @Bean("WaitCancel")
    SubCommand waitCancel() {
        return context -> {
            System.out.println("待機を始めます");
            while (!context.isCancelled()) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    System.out.println("割り込みを受けました");
                }
            }
            System.out.println("中断を受け取りました");
            return ExitStatus.NORMAL;
        };
    }

    /** 割り込まれたら、InterruptedException をそのまま投げて終わる（ありがちな書き方）。 */
    @Bean("ThrowOnCancel")
    SubCommand throwOnCancel() {
        return _ -> {
            System.out.println("待機を始めます");
            Thread.sleep(60_000);
            return ExitStatus.NORMAL;
        };
    }

    /** Error を投げる（中断の受け取りの仕掛けが、Error のあとに残らないことの確認用）。 */
    @Bean("ThrowError")
    SubCommand throwError() {
        return _ -> {
            throw new AssertionError("致命的な誤り");
        };
    }

    /** 中断を無視して待ち続ける（打ち切りの確認用）。 */
    @Bean("IgnoreCancel")
    SubCommand ignoreCancel() {
        return _ -> {
            System.out.println("待機を始めます");
            long until = System.nanoTime() + 60_000_000_000L;
            while (System.nanoTime() < until) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    // 中断を無視する
                }
            }
            return ExitStatus.NORMAL;
        };
    }
}
