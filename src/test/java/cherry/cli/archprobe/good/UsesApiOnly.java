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

package cherry.cli.archprobe.good;

import cherry.cli.core.ExitStatus;
import cherry.cli.core.argument.ArgumentSpec;

/**
 * {@code CliArchRules} の確認用：サブコマンドを書くための型だけを使う。
 *
 * <p>ArchUnit がクラスファイルを読むためだけのクラスで、どこからも呼ばない（未使用の警告を抑止する）。
 */
@SuppressWarnings("unused")
public final class UsesApiOnly {

    private UsesApiOnly() {
    }

    static ExitStatus status() {
        return ArgumentSpec.none().arguments().isEmpty() ? ExitStatus.NORMAL : ExitStatus.ERROR;
    }
}
