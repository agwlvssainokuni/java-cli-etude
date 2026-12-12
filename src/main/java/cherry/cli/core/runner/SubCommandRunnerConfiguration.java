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

import cherry.cli.core.config.CliProperties;
import cherry.filespace.FileSpaces;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * サブコマンドを実行する仕組み（{@link SubCommandRunner} と、その台帳）の Bean を登録する。
 *
 * <p>自動構成として登録する（{@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}）。
 * アプリケーションは、この仕組みをコンポーネントスキャンする必要がない。
 */
@AutoConfiguration
public class SubCommandRunnerConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public SubCommandRunnerConfiguration() {
    }

    /**
     * サブコマンドの台帳を作る。
     *
     * @param beanFactory サブコマンドの Bean を探す Bean ファクトリ
     * @return 台帳
     */
    @Bean
    SubCommandRegistry subCommandRegistry(ListableBeanFactory beanFactory) {
        return new SubCommandRegistry(beanFactory);
    }

    /**
     * サブコマンドを実行する Runner を作る。
     *
     * @param registry サブコマンドの台帳
     * @param fileSpaces ファイル領域
     * @param properties CLI の設定（中断を受け取ってから待つ時間）
     * @return Runner
     */
    @Bean
    SubCommandRunner subCommandRunner(SubCommandRegistry registry, FileSpaces fileSpaces, CliProperties properties) {
        return new SubCommandRunner(registry, fileSpaces, properties.shutdown().gracePeriod());
    }
}
