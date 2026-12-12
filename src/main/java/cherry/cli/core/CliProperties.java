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

import cherry.filespace.config.TransferAction;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * CLI の設定（{@code cli.*}）。Spring Boot のパラメータ（{@code --cli.run-name=run-1} など）や
 * {@code application.yml} で指定する。
 *
 * @param runName 実行識別名。指定すると、サブコマンドの実行中に基盤の {@code ExecutionContext.RUN_NAME} を束縛する
 * @param fileSpace ファイル領域の設定。指定しなければ、サブコマンドはファイル操作の窓口を使えない
 */
@ConfigurationProperties("cli")
public record CliProperties(@Nullable String runName, @Nullable FileSpaceProperties fileSpace) {

    /**
     * ファイル領域の設定（{@code cli.file-space.*}）。領域はすべて基底ディレクトリ {@code app} の中に置く。
     * 値の検証は基盤の設定の構築時の検査に任せる。
     *
     * @param baseDirectory 基底ディレクトリ {@code app} の実際のディレクトリ（あらかじめ存在していること）
     * @param tempSpace 一時領域のサブパス（既定は {@code temp}）
     * @param spaces 機能ID 領域。キーは機能ID（= サブコマンド名）、値は基底ディレクトリからのサブパス
     * @param sharedSpaces 共用領域。キーは共用領域の ID
     * @param runSpaces 実行領域
     * @param transfers 機能ID どうしの copy / move の許可ルール
     */
    public record FileSpaceProperties(
            String baseDirectory,
            @DefaultValue("temp") String tempSpace,
            @DefaultValue Map<String, String> spaces,
            @DefaultValue Map<String, SharedSpaceProperties> sharedSpaces,
            @DefaultValue List<RunSpaceProperties> runSpaces,
            @DefaultValue List<TransferProperties> transfers) {

        /**
         * 受け取った値を不変にする。
         *
         * @param baseDirectory 基底ディレクトリ
         * @param tempSpace 一時領域のサブパス
         * @param spaces 機能ID 領域
         * @param sharedSpaces 共用領域
         * @param runSpaces 実行領域
         * @param transfers 許可ルール
         */
        public FileSpaceProperties {
            spaces = Map.copyOf(spaces);
            sharedSpaces = Map.copyOf(sharedSpaces);
            runSpaces = List.copyOf(runSpaces);
            transfers = List.copyOf(transfers);
        }
    }

    /**
     * 共用領域 1 つ分の設定。
     *
     * @param subPath 基底ディレクトリからのサブパス
     * @param functionIds 使ってよい機能ID
     */
    public record SharedSpaceProperties(String subPath, @DefaultValue List<String> functionIds) {

        /**
         * 受け取った値を不変にする。
         *
         * @param subPath サブパス
         * @param functionIds 使ってよい機能ID
         */
        public SharedSpaceProperties {
            functionIds = List.copyOf(functionIds);
        }
    }

    /**
     * 実行領域 1 つ分の設定。
     *
     * @param functionId 持ち主の機能ID
     * @param runName 実行識別名
     * @param subPath 基底ディレクトリからのサブパス
     */
    public record RunSpaceProperties(String functionId, String runName, String subPath) {
    }

    /**
     * 許可ルール 1 つ分の設定。
     *
     * @param from 送信元の機能ID
     * @param to 送信先の機能ID
     * @param actions 許可する操作
     */
    public record TransferProperties(String from, String to, @DefaultValue List<TransferAction> actions) {

        /**
         * 受け取った値を不変にする。
         *
         * @param from 送信元の機能ID
         * @param to 送信先の機能ID
         * @param actions 許可する操作
         */
        public TransferProperties {
            actions = List.copyOf(actions);
        }
    }
}
