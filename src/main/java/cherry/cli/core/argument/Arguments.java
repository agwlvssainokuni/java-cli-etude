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

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** {@link ArgumentSpec} にしたがって解析した引数。省略時の値は補ってある。 */
public final class Arguments {

    private final ArgumentSpec spec;
    private final Map<String, String> raws;
    private final Map<String, Object> values;

    Arguments(ArgumentSpec spec, Map<String, String> raws, Map<String, Object> values) {
        this.spec = spec;
        this.raws = Collections.unmodifiableMap(new LinkedHashMap<>(raws));
        this.values = Map.copyOf(values);
    }

    /**
     * 引数の値を返す。
     *
     * @param <T> 値の型
     * @param argument 引数の定義
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない定義の場合（プログラムの誤り）
     */
    public <T> Optional<T> find(Argument<T> argument) {
        if (!spec.contains(argument)) {
            throw new IllegalArgumentException("引数の仕様にない定義です: " + argument.name());
        }
        return value(argument.name());
    }

    /**
     * 値がある引数の値を返す（必須の引数、省略時の値がある引数に使う）。
     *
     * @param <T> 値の型
     * @param argument 引数の定義
     * @return 値
     * @throws IllegalArgumentException 仕様にない定義の場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public <T> T get(Argument<T> argument) {
        return find(argument).orElseThrow(() -> noValue(argument.name()));
    }

    /**
     * 名前と型を指定して、引数の値を返す（独自の型に使う）。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型（定義と同じインスタンス）
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public <T> Optional<T> find(String name, ArgumentType<T> type) {
        Argument<?> argument = spec.argument(name)
                .orElseThrow(() -> new IllegalArgumentException("引数の仕様にない名前です: " + name));
        if (argument.type() != type) {
            throw new IllegalArgumentException("引数 " + name + " の型は " + argument.type().displayName() + " です。"
                    + type.displayName() + " としては取り出せません");
        }
        return value(name);
    }

    /**
     * 名前と型を指定して、値がある引数の値を返す（独自の型に使う）。
     *
     * @param <T> 値の型
     * @param name 引数名
     * @param type 値の型（定義と同じインスタンス）
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public <T> T get(String name, ArgumentType<T> type) {
        return find(name, type).orElseThrow(() -> noValue(name));
    }

    /**
     * 文字列の引数の値を返す（{@link ArgumentType#STRING} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<String> findString(String name) {
        return find(name, ArgumentType.STRING);
    }

    /**
     * 値がある文字列の引数の値を返す（{@link ArgumentType#STRING} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public String getString(String name) {
        return get(name, ArgumentType.STRING);
    }

    /**
     * 整数（int）の引数の値を返す（{@link ArgumentType#INTEGER} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<Integer> findInteger(String name) {
        return find(name, ArgumentType.INTEGER);
    }

    /**
     * 値がある整数（int）の引数の値を返す（{@link ArgumentType#INTEGER} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public Integer getInteger(String name) {
        return get(name, ArgumentType.INTEGER);
    }

    /**
     * 整数（long）の引数の値を返す（{@link ArgumentType#LONG} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<Long> findLong(String name) {
        return find(name, ArgumentType.LONG);
    }

    /**
     * 値がある整数（long）の引数の値を返す（{@link ArgumentType#LONG} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public Long getLong(String name) {
        return get(name, ArgumentType.LONG);
    }

    /**
     * 10 進数の引数の値を返す（{@link ArgumentType#DECIMAL} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<BigDecimal> findDecimal(String name) {
        return find(name, ArgumentType.DECIMAL);
    }

    /**
     * 値がある10 進数の引数の値を返す（{@link ArgumentType#DECIMAL} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public BigDecimal getDecimal(String name) {
        return get(name, ArgumentType.DECIMAL);
    }

    /**
     * 真偽値の引数の値を返す（{@link ArgumentType#BOOLEAN} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<Boolean> findBoolean(String name) {
        return find(name, ArgumentType.BOOLEAN);
    }

    /**
     * 値がある真偽値の引数の値を返す（{@link ArgumentType#BOOLEAN} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public Boolean getBoolean(String name) {
        return get(name, ArgumentType.BOOLEAN);
    }

    /**
     * 日付の引数の値を返す（{@link ArgumentType#DATE} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<LocalDate> findDate(String name) {
        return find(name, ArgumentType.DATE);
    }

    /**
     * 値がある日付の引数の値を返す（{@link ArgumentType#DATE} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public LocalDate getDate(String name) {
        return get(name, ArgumentType.DATE);
    }

    /**
     * 日時の引数の値を返す（{@link ArgumentType#DATE_TIME} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<LocalDateTime> findDateTime(String name) {
        return find(name, ArgumentType.DATE_TIME);
    }

    /**
     * 値がある日時の引数の値を返す（{@link ArgumentType#DATE_TIME} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public LocalDateTime getDateTime(String name) {
        return get(name, ArgumentType.DATE_TIME);
    }

    /**
     * 文字コードの引数の値を返す（{@link ArgumentType#CHARSET} で定義した引数）。
     *
     * @param name 引数名
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public Optional<Charset> findCharset(String name) {
        return find(name, ArgumentType.CHARSET);
    }

    /**
     * 値がある文字コードの引数の値を返す（{@link ArgumentType#CHARSET} で定義した引数）。
     *
     * @param name 引数名
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public Charset getCharset(String name) {
        return get(name, ArgumentType.CHARSET);
    }

    /**
     * リストの引数の値を返す（{@code builder().list(...)} または {@link ArgumentType#listOf} で定義した引数）。
     *
     * @param <E> 要素の型
     * @param name 引数名
     * @param element 要素の型（定義と同じインスタンス）
     * @return 値（変更できないリスト。空の値なら空のリスト）。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public <E> Optional<List<E>> findList(String name, ArgumentType<E> element) {
        return find(name, ArgumentType.listOf(element));
    }

    /**
     * 値があるリストの引数の値を返す（{@code builder().list(...)} または {@link ArgumentType#listOf} で定義した引数）。
     *
     * @param <E> 要素の型
     * @param name 引数名
     * @param element 要素の型（定義と同じインスタンス）
     * @return 値（変更できないリスト。空の値なら空のリスト）
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public <E> List<E> getList(String name, ArgumentType<E> element) {
        return get(name, ArgumentType.listOf(element));
    }

    /**
     * 列挙型の引数の値を返す（{@link ArgumentType#enumOf} で定義した引数）。
     *
     * @param <E> 列挙型
     * @param name 引数名
     * @param enumType 列挙型のクラス
     * @return 値。指定がなく、省略時の値もなければ空
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     */
    public <E extends Enum<E>> Optional<E> findEnum(String name, Class<E> enumType) {
        return find(name, ArgumentType.enumOf(enumType));
    }

    /**
     * 値がある列挙型の引数の値を返す（{@link ArgumentType#enumOf} で定義した引数）。
     *
     * @param <E> 列挙型
     * @param name 引数名
     * @param enumType 列挙型のクラス
     * @return 値
     * @throws IllegalArgumentException 仕様にない名前の場合、定義の型と違う場合（プログラムの誤り）
     * @throws IllegalStateException 値がない場合
     */
    public <E extends Enum<E>> E getEnum(String name, Class<E> enumType) {
        return get(name, ArgumentType.enumOf(enumType));
    }

    /**
     * 値がある引数を、名前と文字列の値の対応で返す（記録用）。
     *
     * <p>指定した引数を指定した順に並べ、続けて省略時の値を補った引数を定義した順に並べる。
     * 省略時の値は、コマンドラインでの書き方（{@link ArgumentType#format}）にしたもの。
     * 秘密の値（{@link Argument#sensitive()}）は {@value Argument#MASKED} にする。
     *
     * @return 名前と文字列の値の対応（変更不可）
     */
    public Map<String, String> asMap() {
        return raws;
    }

    /**
     * 実行識別名（{@value ArgumentSpec#RUN_NAME}）を返す。サブコマンドは {@link cherry.cli.core.CommandContext#runName()} で取り出す。
     *
     * @return 実行識別名。受け取らない（{@link ArgumentSpecBuilder#runName(String)} を宣言していない）、または省略した場合は空
     */
    public Optional<String> runName() {
        return spec.acceptsRunName() ? find(ArgumentSpec.RUN_NAME, ArgumentSpec.RUN_NAME_TYPE) : Optional.empty();
    }

    /**
     * 試しに動かす指定（{@value ArgumentSpec#DRY_RUN}）を返す。サブコマンドは {@link cherry.cli.core.CommandContext#dryRun()} で取り出す。
     *
     * @return {@code dry-run=true} なら {@code true}。受け取らない（{@link ArgumentSpecBuilder#dryRun(String)} を宣言していない）、
     *     または省略した場合は {@code false}
     */
    public boolean dryRun() {
        return spec.acceptsDryRun() && find(ArgumentSpec.DRY_RUN, ArgumentType.DRY_RUN_FLAG).orElse(Boolean.FALSE);
    }

    private <T> Optional<T> value(String name) {
        @SuppressWarnings("unchecked") // parse で定義の型により変換した値で、呼び出し側で定義の型を照合済み
        T value = (T) values.get(name);
        return Optional.ofNullable(value);
    }

    private static IllegalStateException noValue(String name) {
        return new IllegalStateException("引数に値がありません: " + name);
    }
}
