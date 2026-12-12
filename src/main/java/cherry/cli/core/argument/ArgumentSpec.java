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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * サブコマンドが受け取る引数の仕様。{@link Argument} の並び。
 *
 * <p>コマンドラインでは、引数を {@code name=value} の形で指定する。値は最初の {@code =} より後ろのすべて
 * （空文字や {@code =} を含んでよい）で、{@link Argument#type()} で型付きの値に変換する。
 * 次の場合は {@link ArgumentException} にする。
 * <ul>
 *   <li>{@code =} を含まない、または名前が空
 *   <li>仕様にない名前
 *   <li>同じ名前を 2 回以上指定した
 *   <li>値を型に変換できない
 *   <li>必須の引数がない
 * </ul>
 * 誤りは 1 つだけ報告する。引数を指定された順に調べて最初の誤りを報告し、必須の引数の欠落は、
 * 指定された引数に誤りがないときだけ報告する。
 */
public final class ArgumentSpec {

    /**
     * 実行識別名の引数名。{@link ArgumentSpecBuilder#runName(String)} で宣言したサブコマンドだけが受け取る。
     * 値は {@link cherry.cli.core.CommandContext#runName()} で取り出し、実行中は基盤の {@code ExecutionContext.RUN_NAME} に束縛する。
     */
    public static final String RUN_NAME = "run-name";

    /** 実行識別名の型。基盤の規則にそろえ、空文字と {@code /} を含む値を拒否する。 */
    static final ArgumentType<String> RUN_NAME_TYPE = ArgumentType.of("実行識別名", s -> {
        if (s.isEmpty() || s.contains("/")) {
            throw new IllegalArgumentException("実行識別名は空でなく、/ を含まない値にしてください: " + s);
        }
        return s;
    });

    /**
     * 試しに動かす指定の引数名。{@link ArgumentSpecBuilder#dryRun(String)} で宣言したサブコマンドだけが受け取る
     * （{@code dry-run=true}。省略時は {@code false}）。値は {@link cherry.cli.core.CommandContext#dryRun()} で取り出す。
     */
    public static final String DRY_RUN = "dry-run";

    private static final ArgumentSpec NONE = new ArgumentSpec(Map.of());

    private final Map<String, Argument<?>> arguments;

    private ArgumentSpec(Map<String, Argument<?>> arguments) {
        this.arguments = arguments;
    }

    /**
     * 引数を取らない仕様を返す。
     *
     * @return 引数を取らない仕様
     */
    public static ArgumentSpec none() {
        return NONE;
    }

    /**
     * 仕様を組み立てるビルダーを返す。
     *
     * <p>{@link Argument} の定数を加える（{@link ArgumentSpecBuilder#add}）ほか、型名のメソッドで引数を定義できる。
     * 型名のメソッドは、省略時の値を渡さなければ必須、渡せば任意（省略時はその値）になる。
     * 直後に {@link ArgumentSpecBuilder#optional()} を呼ぶと、任意（省略時は値なし）になる。
     * 型名のメソッドで定義した引数は、{@link Arguments#getString(String)} などの型名のゲッターで取り出す。
     *
     * <pre>{@code
     * ArgumentSpec.builder()
     *         .string("file", "入力ファイル")                          // 必須
     *         .string("output", "出力ファイル").optional()             // 任意・省略時は値なし
     *         .charset("encoding", StandardCharsets.UTF_8, "文字コード") // 任意・省略時は UTF-8
     *         .integer("limit", 100, "上限")
     *         .add(DATE)                                             // Argument の定数
     *         .runName("実行識別名").optional()                         // run-name=...（任意）
     *         .build();
     * }</pre>
     *
     * @return ビルダー
     */
    public static ArgumentSpecBuilder builder() {
        return new ArgumentSpecBuilder();
    }

    /** ビルダーが加えた引数から仕様を作る。引数がなければ {@link #none()} を返す。 */
    static ArgumentSpec from(Map<String, Argument<?>> arguments) {
        return arguments.isEmpty() ? NONE : new ArgumentSpec(Collections.unmodifiableMap(new LinkedHashMap<>(arguments)));
    }

    /**
     * 引数の定義を、定義した順に返す。
     *
     * @return 引数の定義
     */
    public List<Argument<?>> arguments() {
        return List.copyOf(arguments.values());
    }

    /**
     * 実行識別名（{@value #RUN_NAME}）を受け取るか。
     *
     * @return {@link ArgumentSpecBuilder#runName(String)} で宣言していれば {@code true}
     */
    boolean acceptsRunName() {
        return arguments.containsKey(RUN_NAME);
    }

    /**
     * 試しに動かす指定（{@value #DRY_RUN}）を受け取るか。
     *
     * @return {@link ArgumentSpecBuilder#dryRun(String)} で宣言していれば {@code true}
     */
    boolean acceptsDryRun() {
        return arguments.containsKey(DRY_RUN);
    }

    /**
     * 名前で引数の定義を返す。
     *
     * @param name 引数名
     * @return 引数の定義。仕様にない名前なら空
     */
    Optional<Argument<?>> argument(String name) {
        return Optional.ofNullable(arguments.get(name));
    }

    /**
     * 引数がこの仕様の定義か。
     *
     * @param argument 引数の定義
     * @return この仕様の定義なら {@code true}
     */
    boolean contains(Argument<?> argument) {
        return argument.equals(arguments.get(argument.name()));
    }

    /**
     * コマンドラインの引数（{@code name=value} の列）を解析する。
     *
     * @param rawArguments コマンドラインの引数（サブコマンド名より後ろ）
     * @return 解析した引数（省略時の値を補ったもの）
     * @throws ArgumentException 引数が仕様に合わない場合
     * @throws IllegalStateException 型の変換の関数が {@code null} を返した場合（プログラムの誤り）
     */
    public Arguments parse(List<String> rawArguments) throws ArgumentException {
        return ArgumentParser.parse(this, rawArguments);
    }
}
