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

/** サブコマンドの終了状態と、対応する終了コード。 */
public enum ExitStatus {

    /** 正常。 */
    NORMAL(0),

    /** 警告（処理は完了したが、注意すべきことがあった）。 */
    WARNING(4),

    /** 異常（引数の誤り、処理の失敗）。 */
    ERROR(8);

    private final int code;

    ExitStatus(int code) {
        this.code = code;
    }

    /**
     * 終了コードを返す。
     *
     * @return 終了コード
     */
    public int code() {
        return code;
    }
}
