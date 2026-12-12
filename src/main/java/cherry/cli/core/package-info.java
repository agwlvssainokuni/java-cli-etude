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

/**
 * サブコマンドを書くための型（{@link cherry.cli.core.SubCommand}・{@link cherry.cli.core.CommandContext}・{@link cherry.cli.core.ExitStatus}）。
 * 引数は {@link cherry.cli.core.argument}、実行の仕組みは {@link cherry.cli.core.runner}、設定は {@link cherry.cli.core.config}。
 *
 * <p>このパッケージの型は、注釈がない限り {@code null} を取らない（{@link org.jspecify.annotations.NullMarked}）。
 */
@NullMarked
package cherry.cli.core;

import org.jspecify.annotations.NullMarked;
