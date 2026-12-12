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

import cherry.cli.core.CliProperties.FileSpaceProperties;
import cherry.cli.core.CliProperties.RunSpaceProperties;
import cherry.cli.core.CliProperties.SharedSpaceProperties;
import cherry.cli.core.CliProperties.TransferProperties;
import cherry.filespace.FileSpaces;
import cherry.filespace.config.BaseDirectory;
import cherry.filespace.config.FileSpacesConfig;
import cherry.filespace.config.RunSpaceDefinition;
import cherry.filespace.config.SharedSpaceDefinition;
import cherry.filespace.config.SpaceDefinition;
import cherry.filespace.config.TransferRule;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ファイル領域の設定（{@code cli.file-space.*}）から、基盤の {@link FileSpaces} の Bean を作る。
 *
 * <p>{@code cli.file-space.base-directory} を指定したときだけ作る。設定の誤りは起動時に
 * {@link IllegalArgumentException} になり、CLI は {@link ExitStatus#ERROR} で終わる。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "cli.file-space", name = "base-directory")
public class FileSpacesConfiguration {

    /**
     * {@link FileSpaces} の Bean を作る。
     *
     * @param properties CLI の設定
     * @return 初期化した {@link FileSpaces}
     */
    @Bean
    public FileSpaces fileSpaces(CliProperties properties) {
        FileSpaceProperties fileSpace = properties.fileSpace();
        if (fileSpace == null) {
            throw new IllegalStateException("cli.file-space が設定されていません");
        }
        return FileSpaces.initialize(toFileSpacesConfig(fileSpace));
    }

    /** CLI の設定から、基盤の設定を組み立てる。基底ディレクトリは基盤が必須とする {@code app} の 1 つだけ。 */
    static FileSpacesConfig toFileSpacesConfig(FileSpaceProperties properties) {
        String app = FileSpacesConfig.APP_BASE_DIRECTORY;
        List<SpaceDefinition> spaces = new ArrayList<>();
        for (Map.Entry<String, String> space : new TreeMap<>(properties.spaces()).entrySet()) {
            spaces.add(SpaceDefinition.function(space.getKey(), app, space.getValue()));
        }
        spaces.add(SpaceDefinition.temp(app, properties.tempSpace()));
        List<SharedSpaceDefinition> sharedSpaces = new ArrayList<>();
        for (Map.Entry<String, SharedSpaceProperties> shared : new TreeMap<>(properties.sharedSpaces()).entrySet()) {
            sharedSpaces.add(new SharedSpaceDefinition(shared.getKey(), app, shared.getValue().subPath(),
                    Set.copyOf(shared.getValue().functionIds())));
        }
        List<RunSpaceDefinition> runSpaces = new ArrayList<>();
        for (RunSpaceProperties run : properties.runSpaces()) {
            runSpaces.add(new RunSpaceDefinition(run.functionId(), run.runName(), app, run.subPath()));
        }
        List<TransferRule> transfers = new ArrayList<>();
        for (TransferProperties transfer : properties.transfers()) {
            transfers.add(new TransferRule(transfer.from(), transfer.to(), Set.copyOf(transfer.actions())));
        }
        return new FileSpacesConfig(
                List.of(new BaseDirectory(app, Path.of(properties.baseDirectory()))),
                spaces,
                transfers,
                sharedSpaces,
                runSpaces);
    }
}
