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

package cherry.cli.core.testing;

/**
 * {@link CliTester} で実行した結果（1 回の実行の終了コードと、その実行で出た標準出力・標準エラー）。
 *
 * <p>ログ（Spring Boot の既定の設定では標準出力）も {@link #out()} に入る。
 *
 * @param exitCode 終了コード
 * @param out 標準出力
 * @param err 標準エラー
 */
public record CliResult(int exitCode, String out, String err) {

    /**
     * 標準出力と標準エラーをつなげたものを返す（どちらに出たかを問わずに確かめるときに使う）。
     *
     * @return 標準出力のあとに標準エラーをつなげた文字列
     */
    public String all() {
        return out + err;
    }
}
