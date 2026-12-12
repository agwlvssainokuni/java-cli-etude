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

package cherry.cli.core.runner;

import cherry.cli.core.ExitStatus;
import java.time.Duration;
import java.util.function.IntConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 実行中のサブコマンドを、中断（Ctrl+C・SIGTERM）から守るシャットダウンフック。
 *
 * <p>中断を受け取ったら、サブコマンドに中断を要求し（{@link Cancellation#request()}）、終わるのを待ってから
 * （上限は {@code gracePeriod}）、JVM を止める。シャットダウンの最中は {@link System#exit} を呼べないので、
 * {@link Runtime#halt} で終了コードを決める。中断より先にサブコマンドが終わっていたら、その終了状態の終了コードで止める。
 *
 * <p>ログは、実行の流れのログと同じロガー（{@link SubCommandRunner}）に出す。
 */
final class ShutdownGuard {

    private static final Logger log = LoggerFactory.getLogger(SubCommandRunner.class);

    private final String name;
    private final Cancellation cancellation;
    private final Duration gracePeriod;
    private final IntConsumer halt;
    private final Thread hook;

    /**
     * フックを作る（登録はしない）。
     *
     * @param name サブコマンド名
     * @param cancellation 中断の要求
     * @param gracePeriod 中断を受け取ってから、サブコマンドが終わるのを待つ時間の上限
     * @param halt JVM を止める処理（終了コードを受け取る。本番は {@link Runtime#halt}）
     */
    ShutdownGuard(String name, Cancellation cancellation, Duration gracePeriod, IntConsumer halt) {
        this.name = name;
        this.cancellation = cancellation;
        this.gracePeriod = gracePeriod;
        this.halt = halt;
        this.hook = new Thread(this::onShutdown, "cli-shutdown");
    }

    /**
     * フックを作って JVM に登録する。
     *
     * @param name サブコマンド名
     * @param cancellation 中断の要求
     * @param gracePeriod 中断を受け取ってから、サブコマンドが終わるのを待つ時間の上限
     * @return 登録したフック
     */
    static ShutdownGuard install(String name, Cancellation cancellation, Duration gracePeriod) {
        ShutdownGuard guard = new ShutdownGuard(name, cancellation, gracePeriod, Runtime.getRuntime()::halt);
        Runtime.getRuntime().addShutdownHook(guard.hook);
        return guard;
    }

    /**
     * 中断を要求されていなければ、フックを外す。中断を要求されていれば、シャットダウンの最中なので外さない
     * （フックが JVM を止める）。外す直前にシャットダウンが始まった場合も、フックに任せる。
     */
    void uninstall() {
        if (cancellation.isRequested()) {
            return;
        }
        try {
            Runtime.getRuntime().removeShutdownHook(hook);
        } catch (IllegalStateException e) {
            // 終わった直後にシャットダウンが始まった。フックが、この終了状態で JVM を止める
        }
    }

    /**
     * フックの本体：中断を受け取ったときの扱い。
     */
    void onShutdown() {
        if (!cancellation.request()) {
            // 中断より先にサブコマンドが終わっていた
            ExitStatus status = cancellation.status();
            halt.accept(status == null ? ExitStatus.ERROR.code() : status.code());
            return;
        }
        log.warn("中断を受け取りました。サブコマンドが終わるのを待ちます（上限 {}）: {}", gracePeriod, name);
        try {
            if (!cancellation.awaitFinish(gracePeriod)) {
                log.error("サブコマンドが {} 以内に終わらなかったので、打ち切ります: {}", gracePeriod, name);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        halt.accept(ExitStatus.ERROR.code());
    }

    /**
     * JVM に登録するスレッドを返す（テスト用）。
     *
     * @return フックのスレッド
     */
    Thread hook() {
        return hook;
    }
}
