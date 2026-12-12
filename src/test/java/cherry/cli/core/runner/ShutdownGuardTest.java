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
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 中断を受け取ったときのフックの判断を、JVM を止める処理を差し替えて、同じ JVM の中で確かめる。
 *
 * <p>実際のシグナルでの動きは、別の JVM を起動する {@code ShutdownTest} で確かめる。
 */
@ExtendWith(OutputCaptureExtension.class)
class ShutdownGuardTest {

    /** JVM を止める代わりに、渡された終了コードを記録する（-1 は「止めていない」）。 */
    private final AtomicInteger halted = new AtomicInteger(-1);

    @Test
    void haltsWithStatusWhenFinishedBeforeShutdown(CapturedOutput output) {
        Cancellation cancellation = new Cancellation(Thread.currentThread());
        cancellation.finish(ExitStatus.WARNING);
        new ShutdownGuard("job", cancellation, Duration.ofSeconds(10), halted::set).onShutdown();
        // 先に終わっていたら待たずに、その終了状態の終了コードで止める。中断を受け取ったとは記録しない
        assertThat(halted).hasValue(4);
        assertThat(cancellation.isRequested()).isFalse();
        assertThat(output.getOut()).doesNotContain("中断を受け取りました");
    }

    @Test
    void waitsForSubcommandAndHaltsWithError(CapturedOutput output) throws InterruptedException {
        CountDownLatch sleeping = new CountDownLatch(1);
        Cancellation[] holder = new Cancellation[1];
        Thread worker = new Thread(() -> {
            sleeping.countDown();
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                // 中断の要求で割り込まれたら、後始末をして終わる
                holder[0].finish(ExitStatus.NORMAL);
            }
        });
        Cancellation cancellation = new Cancellation(worker);
        holder[0] = cancellation;
        worker.start();
        assertThat(sleeping.await(10, TimeUnit.SECONDS)).isTrue();

        new ShutdownGuard("job", cancellation, Duration.ofSeconds(10), halted::set).onShutdown();
        // サブコマンドが終わるのを待ってから、8 で止める（サブコマンドの終了状態にかかわらない）
        assertThat(halted).hasValue(8);
        assertThat(cancellation.isRequested()).isTrue();
        assertThat(output.getOut()).contains("中断を受け取りました。サブコマンドが終わるのを待ちます（上限 PT10S）: job")
                .doesNotContain("打ち切ります");
        worker.join(10_000);
    }

    @Test
    void abandonsAfterGracePeriod(CapturedOutput output) {
        Thread idle = new Thread(() -> { });
        Cancellation cancellation = new Cancellation(idle);
        long started = System.nanoTime();
        new ShutdownGuard("job", cancellation, Duration.ofMillis(200), halted::set).onShutdown();
        // 上限を過ぎても終わらなければ、打ち切ったと記録して 8 で止める
        assertThat(halted).hasValue(8);
        assertThat(System.nanoTime() - started).isGreaterThanOrEqualTo(Duration.ofMillis(200).toNanos());
        assertThat(output.getOut()).contains("サブコマンドが PT0.2S 以内に終わらなかったので、打ち切ります: job");
    }

    @Test
    void installsAndUninstallsHook() {
        Cancellation cancellation = new Cancellation(Thread.currentThread());
        ShutdownGuard guard = ShutdownGuard.install("job", cancellation, Duration.ofSeconds(10));
        guard.uninstall();
        // 外したあとは、もう登録されていない（もう一度外そうとすると false）
        assertThat(Runtime.getRuntime().removeShutdownHook(guard.hook())).isFalse();
    }

    @Test
    void keepsHookWhenCancellationRequested() {
        Cancellation cancellation = new Cancellation(new Thread(() -> { }));
        ShutdownGuard guard = ShutdownGuard.install("job", cancellation, Duration.ofSeconds(10));
        try {
            cancellation.request();
            guard.uninstall();
            // 中断を要求されていれば、シャットダウンの最中なので外さない（ここでは登録されたまま）
            assertThat(Runtime.getRuntime().removeShutdownHook(guard.hook())).isTrue();
        } finally {
            Runtime.getRuntime().removeShutdownHook(guard.hook());
        }
    }

    @Test
    void haltsWithErrorWhenInterruptedWhileWaiting() throws InterruptedException {
        Cancellation cancellation = new Cancellation(new Thread(() -> { }));
        ShutdownGuard guard = new ShutdownGuard("job", cancellation, Duration.ofSeconds(60), halted::set);
        boolean[] interruptedAfter = new boolean[1];
        Thread hook = new Thread(() -> {
            guard.onShutdown();
            interruptedAfter[0] = Thread.currentThread().isInterrupted();
        });
        hook.start();
        // 中断を要求して待ち始めたら、フックのスレッドに割り込む
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (!cancellation.isRequested() && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }
        hook.interrupt();
        hook.join(10_000);
        // 待つのをやめても 8 で止め、割り込みの印を立て直す
        assertThat(hook.isAlive()).isFalse();
        assertThat(halted).hasValue(8);
        assertThat(interruptedAfter[0]).isTrue();
    }
}
