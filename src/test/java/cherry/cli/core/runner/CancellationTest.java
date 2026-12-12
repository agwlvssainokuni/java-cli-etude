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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.cli.core.ExitStatus;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

/** 中断の要求と、サブコマンドの終わりの順序（中断のフックとサブコマンドのスレッドの間の取り決め）。 */
class CancellationTest {

    @Test
    void requestBeforeFinishInterruptsWorker() throws InterruptedException {
        CountDownLatch waiting = new CountDownLatch(1);
        AtomicBoolean interrupted = new AtomicBoolean();
        Thread worker = new Thread(() -> {
            waiting.countDown();
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                interrupted.set(true);
            }
        });
        worker.start();
        assertThat(waiting.await(10, TimeUnit.SECONDS)).isTrue();
        Cancellation cancellation = new Cancellation(worker);

        // まだ終わっていないので要求し、実行するスレッドに割り込む
        assertThat(cancellation.request()).isTrue();
        assertThat(cancellation.isRequested()).isTrue();
        worker.join(10_000);
        assertThat(interrupted).isTrue();

        // 終わったら、待っている側に知らせ、終了状態を渡す
        cancellation.finish(ExitStatus.ERROR);
        assertThat(cancellation.awaitFinish(Duration.ofSeconds(1))).isTrue();
        assertThat(cancellation.status()).isEqualTo(ExitStatus.ERROR);
    }

    @Test
    void finishBeforeRequestKeepsStatusAndDoesNotInterrupt() {
        Cancellation cancellation = new Cancellation(Thread.currentThread());
        cancellation.finish(ExitStatus.WARNING);

        // 先に終わっていたら要求しない（フックは、この終了状態で JVM を止める）
        assertThat(cancellation.request()).isFalse();
        assertThat(cancellation.isRequested()).isFalse();
        assertThat(cancellation.status()).isEqualTo(ExitStatus.WARNING);
        assertThat(Thread.interrupted()).as("割り込まれていない").isFalse();
    }

    @Test
    void awaitFinishTimesOutWhileRunning() throws InterruptedException {
        Cancellation cancellation = new Cancellation(new Thread(() -> { }));
        assertThat(cancellation.isRequested()).isFalse();
        assertThat(cancellation.status()).isNull();
        assertThat(cancellation.awaitFinish(Duration.ofMillis(50))).isFalse();
    }
}
