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

import cherry.cli.core.argument.ArgumentSpec;

/**
 * サブコマンド。実装は Spring の Bean として登録する。
 *
 * <p><strong>Bean 名</strong>：サブコマンド名（kebab-case）を PascalCase にしたものを Bean 名にする。
 * たとえばサブコマンド {@code count-lines} は、Bean 名 {@code CountLines} で登録する
 * （{@code @Component("CountLines")}）。対応は {@link cherry.cli.core.runner.SubCommandNames} を参照。
 * {@code help} は使い方を出す組み込みのサブコマンドのために予約していて、Bean 名 {@code Help} のサブコマンドは呼べない。
 *
 * <p><strong>引数</strong>：{@link #argumentSpec()} が返す仕様にしたがって、{@code name=value} の形の引数を解析し、
 * 検証済みの値を {@link CommandContext#arguments()} で渡す。仕様に反する引数は、{@link #execute} を呼ぶ前に
 * {@link ExitStatus#ERROR} にする。
 *
 * <p><strong>ファイル</strong>：ファイルを扱う場合は {@link CommandContext#fileSpaceManager()} を使い（開閉は仕組みが行う）、
 * {@code java.nio.file.Files} などを直接使わない。実行中は、機能ID としてサブコマンド名が束縛されている。
 */
public interface SubCommand {

    /**
     * 使い方の表示に出す説明を返す。
     *
     * @return 説明（既定は空文字）
     */
    default String description() {
        return "";
    }

    /**
     * このサブコマンドが受け取る引数の仕様を返す。
     *
     * <p>既定では引数を取らない（{@link ArgumentSpec#none()}）。引数を受け取るサブコマンドは上書きする。
     *
     * @return 引数の仕様
     */
    default ArgumentSpec argumentSpec() {
        return ArgumentSpec.none();
    }

    /**
     * サブコマンドを実行する。
     *
     * <p>例外を投げた場合は、仕組みが記録して {@link ExitStatus#ERROR} にする。
     *
     * @param context 実行の文脈（引数、ファイル操作の窓口）
     * @return 終了状態
     * @throws Exception 処理に失敗した場合
     */
    ExitStatus execute(CommandContext context) throws Exception;
}
