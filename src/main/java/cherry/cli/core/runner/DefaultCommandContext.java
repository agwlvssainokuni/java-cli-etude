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

import cherry.cli.core.CommandContext;
import cherry.cli.core.argument.Arguments;
import cherry.filespace.FileSpaceManager;

/**
 * {@link CommandContext} の実装。
 *
 * <p>ファイル操作の窓口は {@link SubCommandRunner} が開いて渡し、サブコマンドの終了時に閉じる。
 * この文脈は窓口を開きも閉じもしない。
 *
 * @param name サブコマンド名
 * @param arguments 解析した引数
 * @param fileSpaceManager ファイル操作の窓口
 * @param cancellation 中断の要求
 */
record DefaultCommandContext(
        String name, Arguments arguments, FileSpaceManager fileSpaceManager, Cancellation cancellation)
        implements CommandContext {

    @Override
    public boolean isCancelled() {
        return cancellation.isRequested();
    }
}
