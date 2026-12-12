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

package cherry.cli.core.argument;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** 引数のテストで共通に使う定義と、多くのテストが使う標準の仕様。 */
final class TestArguments {

    private TestArguments() {
    }

    enum Mode { FULL, DRY_RUN }

    static final Argument<String> FILE = Argument.required("file", ArgumentType.STRING, "入力");
    static final Argument<String> OUTPUT = Argument.optional("output", ArgumentType.STRING, "出力");
    static final Argument<Charset> ENCODING =
            Argument.optional("encoding", ArgumentType.CHARSET, StandardCharsets.UTF_8, "文字コード");
    static final Argument<Integer> LIMIT = Argument.optional("limit", ArgumentType.INTEGER, "上限");
    static final Argument<LocalDate> DATE = Argument.optional("date", ArgumentType.DATE, "基準日");
    static final Argument<Boolean> FORCE = Argument.optional("force", ArgumentType.BOOLEAN, false, "強制");
    static final Argument<Mode> MODE = Argument.optional("mode", ArgumentType.enumOf(Mode.class), Mode.FULL, "モード");

    /**
     * 標準の仕様を作る：{@code file}（必須）・{@code output}（任意・値なし）・{@code encoding}（任意・{@code UTF-8}）・
     * {@code limit}（任意・値なし）・{@code date}（任意・値なし）・{@code force}（任意・{@code false}）・
     * {@code mode}（任意・{@code FULL}）。
     *
     * @return 標準の仕様
     */
    static ArgumentSpec standardSpec() {
        return ArgumentSpec.builder()
                .add(FILE).add(OUTPUT).add(ENCODING).add(LIMIT).add(DATE).add(FORCE).add(MODE).build();
    }
}
