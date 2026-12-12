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

import cherry.filespace.FileSpaceManager;
import cherry.filespace.FileSpaces;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;

/** {@link CommandContext} の実装。ファイル操作の窓口は初回に開き、{@link #close()} で閉じる。 */
final class DefaultCommandContext implements CommandContext, AutoCloseable {

    private final String name;
    private final Arguments arguments;
    private final ObjectProvider<FileSpaces> fileSpaces;
    private @Nullable FileSpaceManager manager;

    DefaultCommandContext(String name, Arguments arguments, ObjectProvider<FileSpaces> fileSpaces) {
        this.name = name;
        this.arguments = arguments;
        this.fileSpaces = fileSpaces;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Arguments arguments() {
        return arguments;
    }

    @Override
    public Optional<String> runName() {
        return arguments.runName();
    }

    @Override
    public FileSpaceManager fileSpaceManager() {
        FileSpaceManager current = manager;
        if (current == null) {
            FileSpaces spaces = fileSpaces.getIfAvailable();
            if (spaces == null) {
                throw new IllegalStateException(
                        "ファイル領域が設定されていません。cli.file-space.base-directory などを指定してください");
            }
            current = spaces.openManager();
            manager = current;
        }
        return current;
    }

    @Override
    public void close() {
        FileSpaceManager current = manager;
        if (current != null) {
            manager = null;
            current.close();
        }
    }
}
