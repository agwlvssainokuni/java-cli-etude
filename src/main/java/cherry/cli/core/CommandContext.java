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

import cherry.cli.core.argument.ArgumentSpecBuilder;
import cherry.cli.core.argument.Arguments;
import cherry.filespace.FileSpaceManager;
import java.util.Optional;

/** サブコマンドの実行の文脈。仕組みが作り、{@link SubCommand#execute} に渡す。 */
public interface CommandContext {

    /**
     * 実行中のサブコマンド名（kebab-case）を返す。ファイル操作の基盤の機能ID と同じ値である。
     *
     * @return サブコマンド名
     */
    String name();

    /**
     * 引数の仕様にしたがって解析した引数を返す。
     *
     * @return 引数
     */
    Arguments arguments();

    /**
     * 実行識別名を返す。
     *
     * <p>引数の仕様で {@link ArgumentSpecBuilder#runName(String)} を宣言したサブコマンドが、
     * {@code run-name=...} で受け取る。指定があれば、実行中は基盤の {@code ExecutionContext.RUN_NAME} に束縛している。
     * {@code arguments().runName()} と同じ。
     *
     * @return 実行識別名。受け取らない、または省略された場合は空
     */
    default Optional<String> runName() {
        return arguments().runName();
    }

    /**
     * 試しに動かす指定を返す。
     *
     * <p>引数の仕様で {@link cherry.cli.core.argument.ArgumentSpecBuilder#dryRun(String)} を宣言したサブコマンドが、
     * {@code dry-run=true} で受け取る。{@code true} のとき、サブコマンドは書き込みなどの副作用を起こさない。
     * {@code arguments().dryRun()} と同じ。
     *
     * @return {@code dry-run=true} なら {@code true}。受け取らない、または省略された場合は {@code false}
     */
    default boolean dryRun() {
        return arguments().dryRun();
    }

    /**
     * 中断（Ctrl+C・SIGTERM）を要求されたかを返す。
     *
     * <p>中断を受け取ると、仕組みはサブコマンドを実行するスレッドに割り込み（{@link Thread#interrupt()}）、
     * サブコマンドが終わるのを待つ（上限は {@code cli.shutdown.grace-period}）。時間のかかるサブコマンドは、
     * これを時々調べるか、{@link InterruptedException} を受けて、後始末をしてから早めに戻る。
     * 中断されたサブコマンドは、戻した終了状態にかかわらず {@link ExitStatus#ERROR} になる。
     *
     * @return 中断を要求されていれば {@code true}
     */
    default boolean isCancelled() {
        return false;
    }

    /**
     * ファイル操作の窓口を返す。
     *
     * <p>窓口は仕組み（{@link cherry.cli.core.runner.SubCommandRunner}）がサブコマンドの実行の前に開き、終了時に閉じる（一時領域も消える）。
     * <strong>サブコマンドは閉じない</strong>（try-with-resources で囲まない）。
     *
     *
     * <p>自分の機能ID 領域は {@code fileSpaceManager().currentSpace()} で取る。
     * 実行識別名（{@link #runName()}）がある場合は、{@code currentRunSpace()} で実行領域を取れる。
     *
     * @return ファイル操作の窓口
     */
    FileSpaceManager fileSpaceManager();
}
