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
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.jspecify.annotations.Nullable;

/**
 * 実行中のサブコマンドへの中断の要求。シャットダウンフック（中断の受け取り）と、サブコマンドを実行するスレッドの間で共有する。
 *
 * <p>中断の要求と、サブコマンドの終わりのどちらが先かを、1 つの鍵で決める。
 */
final class Cancellation {

    private final Thread worker;
    private final CountDownLatch finished = new CountDownLatch(1);
    private boolean requested;
    private @Nullable ExitStatus status;

    /**
     * 中断の要求を作る。
     *
     * @param worker サブコマンドを実行するスレッド（中断の要求で割り込む）
     */
    Cancellation(Thread worker) {
        this.worker = worker;
    }

    /**
     * 中断を要求する。サブコマンドがまだ終わっていなければ、要求を記録し、実行するスレッドに割り込む。
     *
     * @return サブコマンドが既に終わっていれば、その終了状態（要求はしない）。まだ終わっていなければ空（要求した。終わるのを待つ）
     */
    synchronized Optional<ExitStatus> request() {
        if (status != null) {
            return Optional.of(status);
        }
        requested = true;
        worker.interrupt();
        return Optional.empty();
    }

    /**
     * 中断を要求されたか。
     *
     * @return 要求されていれば {@code true}
     */
    synchronized boolean isRequested() {
        return requested;
    }

    /**
     * サブコマンドが終わったことを知らせる（終了のログを出したあとに呼ぶ）。
     *
     * @param exitStatus 終了状態
     */
    synchronized void finish(ExitStatus exitStatus) {
        status = exitStatus;
        finished.countDown();
    }

    /**
     * サブコマンドが終わるのを待つ。
     *
     * @param timeout 待つ時間の上限
     * @return 時間内に終われば {@code true}
     * @throws InterruptedException 待っている間に割り込まれた場合
     */
    boolean awaitFinish(Duration timeout) throws InterruptedException {
        return finished.await(timeout.toNanos(), TimeUnit.NANOSECONDS);
    }
}
