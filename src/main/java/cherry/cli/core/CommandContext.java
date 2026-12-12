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

import cherry.filespace.FileSpaceManager;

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
     * ファイル操作の窓口を返す。初回の呼び出しで開き、サブコマンドの終了時に仕組みが閉じる（一時領域も消える）。
     *
     * <p>自分の機能ID 領域は {@code fileSpaceManager().currentSpace()} で取る。
     * 実行識別名（{@code --cli.run-name=...}）を指定した場合は、{@code currentRunSpace()} で実行領域を取れる。
     *
     * @return ファイル操作の窓口
     * @throws IllegalStateException ファイル領域が設定されていない（{@code cli.file-space.*} がない）場合
     */
    FileSpaceManager fileSpaceManager();
}
